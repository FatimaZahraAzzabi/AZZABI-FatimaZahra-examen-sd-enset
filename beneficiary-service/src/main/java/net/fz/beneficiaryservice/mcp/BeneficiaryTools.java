package net.fz.beneficiaryservice.mcp;

import java.util.List;
import net.fz.beneficiaryservice.query.BeneficiaryEntity;
import net.fz.beneficiaryservice.query.BeneficiaryRepository;
import net.fz.commonapi.BeneficiaryView;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/** Outils MCP en LECTURE SEULE : ils interrogent uniquement le modèle de lecture (partie query). */
@Component
public class BeneficiaryTools {

    private final BeneficiaryRepository repository;

    public BeneficiaryTools(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @Tool(description = "Liste tous les bénéficiaires enregistrés (id, nom, prénom, RIB, type de personne)")
    public List<BeneficiaryView> listBeneficiaries() {
        return repository.findAll().stream().map(BeneficiaryEntity::toView).toList();
    }

    @Tool(description = "Retourne un bénéficiaire à partir de son identifiant")
    public BeneficiaryView getBeneficiary(@ToolParam(description = "Identifiant du bénéficiaire") String id) {
        return repository.findById(id).map(BeneficiaryEntity::toView)
                .orElseThrow(() -> new IllegalArgumentException("Bénéficiaire introuvable : " + id));
    }

    @Tool(description = "Recherche des bénéficiaires dont le nom ou le prénom contient le texte donné")
    public List<BeneficiaryView> searchBeneficiaries(@ToolParam(description = "Texte à chercher") String text) {
        return repository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(text, text).stream()
                .map(BeneficiaryEntity::toView).toList();
    }
}
