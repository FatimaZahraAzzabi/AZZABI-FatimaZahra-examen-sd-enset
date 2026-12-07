package net.fz.transfer.query;

import java.util.NoSuchElementException;
import net.fz.transfer.domain.TransferStatus;
import net.fz.transfer.events.TransferCanceledEvent;
import net.fz.transfer.events.TransferCreatedEvent;
import net.fz.transfer.events.TransferExecutedEvent;
import net.fz.transfer.events.TransferRejectedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ProcessingGroup("transfer-projection")
@Transactional
public class TransferProjection {

    private final TransferRepository repository;

    public TransferProjection(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreatedEvent e) {
        repository.save(new TransferEntity(e.id(), e.beneficiaryId(), e.sourceRib(), e.amount(),
                e.description(), e.date(), e.type()));
    }

    @EventHandler
    public void on(TransferExecutedEvent e) {
        repository.findById(e.id()).ifPresent(t -> t.setStatus(TransferStatus.EXECUTED));
    }

    @EventHandler
    public void on(TransferRejectedEvent e) {
        repository.findById(e.id()).ifPresent(t -> {
            t.setStatus(TransferStatus.REJECTED);
            t.setRejectionReason(e.reason());
        });
    }

    @EventHandler
    public void on(TransferCanceledEvent e) {
        repository.findById(e.id()).ifPresent(t -> t.setStatus(TransferStatus.CANCELED));
    }

    @QueryHandler
    public TransferList handle(GetAllTransfersQuery query) {
        return new TransferList(repository.findAll().stream().limit(query.limit()).map(TransferEntity::toView).toList());
    }

    @QueryHandler
    public TransferView handle(GetTransferByIdQuery query) {
        return repository.findById(query.id()).map(TransferEntity::toView)
                .orElseThrow(() -> new NoSuchElementException("Virement introuvable : " + query.id()));
    }
}
