package net.fz.beneficiaryservice.events;

import net.fz.commonapi.PersonType;

public record BeneficiaryUpdatedEvent(String id, String nom, String prenom, String rib, PersonType typePersonne) {}
