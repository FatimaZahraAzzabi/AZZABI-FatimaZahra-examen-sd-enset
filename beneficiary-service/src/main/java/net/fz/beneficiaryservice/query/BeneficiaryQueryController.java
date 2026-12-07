package net.fz.beneficiaryservice.query;

import java.util.List;
import java.util.concurrent.CompletionException;
import net.fz.commonapi.BeneficiaryView;
import net.fz.commonapi.FindBeneficiaryByIdQuery;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Partie QUERY (lecture) du service. */
@RestController
@RequestMapping("/api/beneficiaries/queries")
public class BeneficiaryQueryController {

    public record EventEntry(long sequence, String type, java.time.Instant timestamp, Object payload) {}

    private final QueryGateway queryGateway;
    private final EventStore eventStore;

    public BeneficiaryQueryController(QueryGateway queryGateway, EventStore eventStore) {
        this.queryGateway = queryGateway;
        this.eventStore = eventStore;
    }

    @GetMapping("/all")
    public List<BeneficiaryView> all() {
        return queryGateway.query(new GetAllBeneficiariesQuery(200), ResponseTypes.instanceOf(BeneficiaryList.class))
                .join().items();
    }

    @GetMapping("/{id}")
    public BeneficiaryView byId(@PathVariable String id) {
        try {
            return queryGateway.query(new FindBeneficiaryByIdQuery(id), ResponseTypes.instanceOf(BeneficiaryView.class)).join();
        } catch (CompletionException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bénéficiaire introuvable");
        }
    }

    /** Historique brut de l'agrégat dans l'Event Store : illustre l'Event Sourcing. */
    @GetMapping("/{id}/events")
    public List<EventEntry> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(e -> new EventEntry(e.getSequenceNumber(), e.getPayloadType().getSimpleName(), e.getTimestamp(), e.getPayload()))
                .toList();
    }
}
