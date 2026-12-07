package ma.enset.beneficiary.events;

import ma.enset.common.PersonType;

public record BeneficiaryCreatedEvent(String id, String nom, String prenom, String rib, PersonType typePersonne) {}
