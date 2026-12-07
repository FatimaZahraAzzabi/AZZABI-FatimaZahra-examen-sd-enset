package ma.enset.transfer.commands;

import java.math.BigDecimal;
import java.util.Date;
import ma.enset.transfer.domain.TransferType;
import ma.enset.transfer.events.TransferCanceledEvent;
import ma.enset.transfer.events.TransferCreatedEvent;
import ma.enset.transfer.events.TransferExecutedEvent;
import ma.enset.transfer.events.TransferRejectedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransferAggregateTest {

    private static final String RIB = "007780000987654321098775";
    private static final Date DATE = new Date(1_700_000_000_000L);

    private FixtureConfiguration<TransferAggregate> fixture;

    private final TransferCreatedEvent created = new TransferCreatedEvent("t1", "b1", RIB,
            new BigDecimal("500"), "Loyer", DATE, TransferType.NORMAL);

    private CreateTransferCommand create(String amount, TransferType type) {
        return new CreateTransferCommand("t1", "b1", RIB, new BigDecimal(amount), "Loyer", DATE, type);
    }

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    // ---- règles à la création

    @Test
    void validTransferIsCreatedAsPending() {
        fixture.givenNoPriorActivity()
                .when(create("500", TransferType.NORMAL))
                .expectSuccessfulHandlerExecution()
                .expectEvents(created);
    }

    @Test
    void amountEqualTo100IsRejected() {
        fixture.givenNoPriorActivity()
                .when(create("100", TransferType.NORMAL))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void amountBelow100IsRejected() {
        fixture.givenNoPriorActivity()
                .when(create("50", TransferType.NORMAL))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void insufficientBalanceIsRejected() {
        fixture.givenNoPriorActivity()
                .when(create("60000", TransferType.NORMAL))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @Test
    void instantTransferIsExecutedImmediately() {
        fixture.givenNoPriorActivity()
                .when(create("500", TransferType.INSTANT))
                .expectEvents(
                        new TransferCreatedEvent("t1", "b1", RIB, new BigDecimal("500"), "Loyer", DATE, TransferType.INSTANT),
                        new TransferExecutedEvent("t1"));
    }

    // ---- transitions d'état

    @Test
    void pendingTransferCanBeExecuted() {
        fixture.given(created).when(new ExecuteTransferCommand("t1"))
                .expectEvents(new TransferExecutedEvent("t1"));
    }

    @Test
    void pendingTransferCanBeRejected() {
        fixture.given(created).when(new RejectTransferCommand("t1", "Compte bloqué"))
                .expectEvents(new TransferRejectedEvent("t1", "Compte bloqué"));
    }

    @Test
    void pendingTransferCanBeCanceled() {
        fixture.given(created).when(new CancelTransferCommand("t1"))
                .expectEvents(new TransferCanceledEvent("t1"));
    }

    @Test
    void executedTransferCannotBeCanceled() {
        fixture.given(created, new TransferExecutedEvent("t1")).when(new CancelTransferCommand("t1"))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @Test
    void canceledTransferCannotBeExecuted() {
        fixture.given(created, new TransferCanceledEvent("t1")).when(new ExecuteTransferCommand("t1"))
                .expectException(IllegalStateException.class);
    }

    @Test
    void rejectedTransferCannotBeExecuted() {
        fixture.given(created, new TransferRejectedEvent("t1", "x")).when(new ExecuteTransferCommand("t1"))
                .expectException(IllegalStateException.class);
    }
}
