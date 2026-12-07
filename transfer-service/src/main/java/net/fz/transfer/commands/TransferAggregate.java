package ma.enset.transfer.commands;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

import net.fz.transfer.commands.CancelTransferCommand;
import net.fz.transfer.commands.CreateTransferCommand;
import net.fz.transfer.domain.TransferStatus;
import net.fz.transfer.domain.TransferType;
import net.fz.transfer.events.TransferCanceledEvent;
import net.fz.transfer.events.TransferCreatedEvent;
import net.fz.transfer.events.TransferExecutedEvent;
import net.fz.transfer.events.TransferRejectedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

/**
 * Agrégat Virement (Event Sourcing). Règles métier :
 *  - création : montant strictement supérieur à 100 DH et solde du compte source suffisant ;
 *  - transitions d'état : PENDING -> EXECUTED | REJECTED | CANCELED ; les autres états sont finaux ;
 *  - un virement INSTANT est exécuté dès sa création.
 */
@Aggregate
public class TransferAggregate {

    static final BigDecimal MIN_AMOUNT = new BigDecimal("100");

    /** Transitions autorisées. */
    static final Map<TransferStatus, Set<TransferStatus>> ALLOWED = Map.of(
            TransferStatus.PENDING, Set.of(TransferStatus.EXECUTED, TransferStatus.REJECTED, TransferStatus.CANCELED),
            TransferStatus.EXECUTED, Set.of(),
            TransferStatus.REJECTED, Set.of(),
            TransferStatus.CANCELED, Set.of());

    @AggregateIdentifier
    private String id;
    private TransferStatus status;

    protected TransferAggregate() {}

    @CommandHandler
    public TransferAggregate(CreateTransferCommand c) {
        if (c.amount() == null || c.amount().compareTo(MIN_AMOUNT) <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement supérieur à 100 DH");
        }
        if (c.sourceRib() == null || c.sourceRib().isBlank()) {
            throw new IllegalArgumentException("Le RIB du compte à débiter est obligatoire");
        }
        if (c.type() == null) {
            throw new IllegalArgumentException("Le type de virement est obligatoire (NORMAL ou INSTANT)");
        }
        if (fetchBalance(c.sourceRib()).compareTo(c.amount()) < 0) {
            throw new IllegalStateException("Solde insuffisant pour effectuer ce virement");
        }
        apply(new TransferCreatedEvent(c.id(), c.beneficiaryId(), c.sourceRib(), c.amount(), c.description(), c.date(), c.type()));
        if (c.type() == TransferType.INSTANT) {
            apply(new TransferExecutedEvent(c.id()));
        }
    }

    @CommandHandler
    public void handle(net.fz.transfer.commands.ExecuteTransferCommand c) {
        checkTransition(TransferStatus.EXECUTED);
        apply(new TransferExecutedEvent(id));
    }

    @CommandHandler
    public void handle(net.fz.transfer.commands.RejectTransferCommand c) {
        checkTransition(TransferStatus.REJECTED);
        apply(new TransferRejectedEvent(id, c.reason()));
    }

    @CommandHandler
    public void handle(CancelTransferCommand c) {
        checkTransition(TransferStatus.CANCELED);
        apply(new TransferCanceledEvent(id));
    }

    @EventSourcingHandler
    void on(TransferCreatedEvent e) {
        this.id = e.id();
        this.status = TransferStatus.PENDING;
    }

    @EventSourcingHandler
    void on(TransferExecutedEvent e) {
        this.status = TransferStatus.EXECUTED;
    }

    @EventSourcingHandler
    void on(TransferRejectedEvent e) {
        this.status = TransferStatus.REJECTED;
    }

    @EventSourcingHandler
    void on(TransferCanceledEvent e) {
        this.status = TransferStatus.CANCELED;
    }

    private void checkTransition(TransferStatus target) {
        if (!ALLOWED.get(status).contains(target)) {
            throw new IllegalStateException("Transition interdite : " + status + " -> " + target);
        }
    }

    /** Simule la vérification du solde auprès du service de comptes (POC) : 50 000 DH pour tout compte. */
    private BigDecimal fetchBalance(String sourceRib) {
        return new BigDecimal("50000");
    }
}
