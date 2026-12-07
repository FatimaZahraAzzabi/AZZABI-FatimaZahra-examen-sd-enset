package net.fz.transfer.query;

import java.util.List;

/** Enveloppe de réponse : évite les problèmes de désérialisation des listes nues. */
public record TransferList(List<TransferView> items) {}
