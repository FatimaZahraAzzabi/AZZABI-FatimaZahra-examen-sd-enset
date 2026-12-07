package ma.enset.beneficiary.query;

import java.util.List;
import ma.enset.common.BeneficiaryView;

/** Enveloppe de réponse : évite les problèmes de désérialisation des listes nues. */
public record BeneficiaryList(List<BeneficiaryView> items) {}
