package ma.enset.transfer.mcp;

import java.util.List;
import ma.enset.transfer.domain.TransferStatus;
import ma.enset.transfer.query.TransferEntity;
import ma.enset.transfer.query.TransferRepository;
import ma.enset.transfer.query.TransferView;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/** Outils MCP en LECTURE SEULE : ils interrogent uniquement le modèle de lecture (partie query). */
@Component
public class TransferTools {

    private final TransferRepository repository;

    public TransferTools(TransferRepository repository) {
        this.repository = repository;
    }

    @Tool(description = "Liste tous les virements (id, bénéficiaire, RIB débité, montant en DH, description, date, type, état)")
    public List<TransferView> listTransfers() {
        return repository.findAll().stream().map(TransferEntity::toView).toList();
    }

    @Tool(description = "Retourne un virement à partir de son identifiant")
    public TransferView getTransfer(@ToolParam(description = "Identifiant du virement") String id) {
        return repository.findById(id).map(TransferEntity::toView)
                .orElseThrow(() -> new IllegalArgumentException("Virement introuvable : " + id));
    }

    @Tool(description = "Liste les virements d'un état donné : PENDING, EXECUTED, REJECTED ou CANCELED")
    public List<TransferView> listTransfersByStatus(@ToolParam(description = "PENDING, EXECUTED, REJECTED ou CANCELED") String status) {
        TransferStatus s;
        try {
            s = TransferStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("État inconnu : " + status + " (PENDING, EXECUTED, REJECTED, CANCELED)");
        }
        return repository.findByStatus(s).stream().map(TransferEntity::toView).toList();
    }

    @Tool(description = "Liste les virements effectués vers un bénéficiaire donné")
    public List<TransferView> listTransfersByBeneficiary(@ToolParam(description = "Identifiant du bénéficiaire") String beneficiaryId) {
        return repository.findByBeneficiaryId(beneficiaryId).stream().map(TransferEntity::toView).toList();
    }
}
