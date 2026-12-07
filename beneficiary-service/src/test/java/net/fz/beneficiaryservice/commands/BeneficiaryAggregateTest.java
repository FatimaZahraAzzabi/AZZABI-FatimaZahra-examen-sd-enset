package net.fz.beneficiaryservice.commands;

import net.fz.beneficiaryservice.events.BeneficiaryCreatedEvent;
import net.fz.commonapi.PersonType;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BeneficiaryAggregateTest {

    private static final String VALID_RIB = "007780000123456789012396";
    private static final String BAD_KEY_RIB = "007780000123456789012397";

    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    void validBeneficiaryIsCreated() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alaoui", "Youssef", VALID_RIB, PersonType.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent("b1", "Alaoui", "Youssef", VALID_RIB, PersonType.PHYSIQUE));
    }

    @Test
    void ribWithWrongKeyIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alaoui", "Youssef", BAD_KEY_RIB, PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void ribWithWrongLengthIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alaoui", "Youssef", "12345", PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void physicalPersonNeedsAFirstName() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Alaoui", " ", VALID_RIB, PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void moralPersonDoesNotNeedAFirstName() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b2", "Societe SARL", null, VALID_RIB, PersonType.MORALE))
                .expectSuccessfulHandlerExecution();
    }
}
