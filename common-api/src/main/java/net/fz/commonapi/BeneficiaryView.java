package net.fz.commonapi;

/** Contrat partagé : vue d'un bénéficiaire, échangée via Axon Server entre services. */
public record BeneficiaryView(String id, String nom, String prenom, String rib, PersonType typePersonne) {}
