package ma.enset.beneficiary.query;

import java.util.NoSuchElementException;
import ma.enset.beneficiary.events.BeneficiaryCreatedEvent;
import ma.enset.beneficiary.events.BeneficiaryDeletedEvent;
import ma.enset.beneficiary.events.BeneficiaryUpdatedEvent;
import ma.enset.common.BeneficiaryView;
import ma.enset.common.FindBeneficiaryByIdQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** CQRS : met à jour le modèle de lecture depuis les événements et répond aux requêtes. */
@Component
@ProcessingGroup("beneficiary-projection")
@Transactional
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    public BeneficiaryProjection(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent e) {
        repository.save(new BeneficiaryEntity(e.id(), e.nom(), e.prenom(), e.rib(), e.typePersonne()));
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent e) {
        repository.findById(e.id()).ifPresent(entity -> {
            entity.update(e.nom(), e.prenom(), e.rib(), e.typePersonne());
            repository.save(entity);
        });
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent e) {
        repository.deleteById(e.id());
    }

    @QueryHandler
    public BeneficiaryList handle(GetAllBeneficiariesQuery query) {
        return new BeneficiaryList(repository.findAll().stream().limit(query.limit()).map(BeneficiaryEntity::toView).toList());
    }

    /** Appelée aussi par transfer-service, à travers Axon Server. */
    @QueryHandler
    public BeneficiaryView handle(FindBeneficiaryByIdQuery query) {
        return repository.findById(query.id()).map(BeneficiaryEntity::toView)
                .orElseThrow(() -> new NoSuchElementException("Bénéficiaire introuvable : " + query.id()));
    }
}
