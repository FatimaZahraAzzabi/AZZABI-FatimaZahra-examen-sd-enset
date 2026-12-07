package ma.enset.transfer.commands;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import ma.enset.common.BeneficiaryView;
import ma.enset.common.FindBeneficiaryByIdQuery;
import ma.enset.transfer.domain.TransferType;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Partie COMMANDE (écriture) du service. */
@RestController
@RequestMapping("/api/transfers/commands")
public class TransferCommandController {

    public record CreateRequest(@NotBlank String beneficiaryId, @NotBlank String sourceRib,
                                @NotNull BigDecimal amount, String description, @NotNull TransferType type) {}

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    public TransferCommandController(CommandGateway commandGateway, QueryGateway queryGateway) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> create(@Valid @RequestBody CreateRequest r) {
        checkBeneficiaryExists(r.beneficiaryId());
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateTransferCommand(id, r.beneficiaryId(), r.sourceRib(), r.amount(),
                r.description(), new Date(), r.type()));
        return Map.of("id", id);
    }

    @PutMapping("/{id}/execute")
    public void execute(@PathVariable String id) {
        commandGateway.sendAndWait(new ExecuteTransferCommand(id));
    }

    @PutMapping("/{id}/reject")
    public void reject(@PathVariable String id, @RequestParam(defaultValue = "Rejeté") String reason) {
        commandGateway.sendAndWait(new RejectTransferCommand(id, reason));
    }

    @PutMapping("/{id}/cancel")
    public void cancel(@PathVariable String id) {
        commandGateway.sendAndWait(new CancelTransferCommand(id));
    }

    /** Communication asynchrone entre micro-services : la requête transite par Axon Server. */
    private void checkBeneficiaryExists(String beneficiaryId) {
        try {
            queryGateway.query(new FindBeneficiaryByIdQuery(beneficiaryId), ResponseTypes.instanceOf(BeneficiaryView.class))
                    .get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Bénéficiaire introuvable (ou beneficiary-service indisponible)");
        }
    }
}
