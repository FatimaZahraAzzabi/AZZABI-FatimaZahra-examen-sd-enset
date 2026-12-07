package ma.enset.beneficiary.commands;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static org.axonframework.modelling.command.AggregateLifecycle.markDeleted;

import java.math.BigInteger;
import ma.enset.beneficiary.events.BeneficiaryCreatedEvent;
import ma.enset.beneficiary.events.BeneficiaryDeletedEvent;
import ma.enset.beneficiary.events.BeneficiaryUpdatedEvent;
import ma.enset.common.PersonType;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

/**
 * Event Sourcing : l'état est reconstruit en rejouant les événements.
 * Les @CommandHandler vérifient les règles métier puis publient un événement ;
 * seuls les @EventSourcingHandler modifient l'état.
 */
@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;

    protected BeneficiaryAggregate() {}

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand c) {
        checkRules(c.nom(), c.prenom(), c.rib(), c.typePersonne());
        apply(new BeneficiaryCreatedEvent(c.id(), c.nom(), c.prenom(), c.rib(), c.typePersonne()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand c) {
        checkRules(c.nom(), c.prenom(), c.rib(), c.typePersonne());
        apply(new BeneficiaryUpdatedEvent(id, c.nom(), c.prenom(), c.rib(), c.typePersonne()));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand c) {
        apply(new BeneficiaryDeletedEvent(id));
    }

    @EventSourcingHandler
    void on(BeneficiaryCreatedEvent e) {
        this.id = e.id();
    }

    @EventSourcingHandler
    void on(BeneficiaryDeletedEvent e) {
        markDeleted();
    }

    // ---------------------------------------------------------------- règles métier

    private void checkRules(String nom, String prenom, String rib, PersonType type) {
        if (type == null) {
            throw new IllegalArgumentException("Le type de personne est obligatoire (PHYSIQUE ou MORALE)");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (type == PersonType.PHYSIQUE && (prenom == null || prenom.isBlank())) {
            throw new IllegalArgumentException("Le prénom est obligatoire pour une personne physique");
        }
        if (!isRibValid(rib)) {
            throw new IllegalArgumentException("RIB invalide : " + rib);
        }
    }

    /**
     * Simule la réponse du service REST de validation de RIB (POC).
     * RIB marocain : 24 chiffres ; la clé (2 derniers chiffres) vaut
     * 97 - ((22 premiers chiffres x 100) modulo 97).
     */
    private boolean isRibValid(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) {
            return false;
        }
        BigInteger body = new BigInteger(rib.substring(0, 22));
        int expectedKey = 97 - body.multiply(BigInteger.valueOf(100)).mod(BigInteger.valueOf(97)).intValue();
        return expectedKey == Integer.parseInt(rib.substring(22));
    }
}
