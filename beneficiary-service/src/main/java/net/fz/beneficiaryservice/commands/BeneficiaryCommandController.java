package net.fz.beneficiaryservice.commands;

import java.util.Map;
import java.util.UUID;
import net.fz.commonapi.PersonType;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Partie COMMANDE (écriture) du service. */
@RestController
@RequestMapping("/api/beneficiaries/commands")
public class BeneficiaryCommandController {

    public record Request(String nom, String prenom, String rib, PersonType typePersonne) {}

    private final CommandGateway commandGateway;

    public BeneficiaryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> create(@RequestBody Request r) {
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateBeneficiaryCommand(id, r.nom(), r.prenom(), r.rib(), r.typePersonne()));
        return Map.of("id", id);
    }

    @PutMapping("/update/{id}")
    public void update(@PathVariable String id, @RequestBody Request r) {
        commandGateway.sendAndWait(new UpdateBeneficiaryCommand(id, r.nom(), r.prenom(), r.rib(), r.typePersonne()));
    }

    @DeleteMapping("/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        commandGateway.sendAndWait(new DeleteBeneficiaryCommand(id));
    }
}
