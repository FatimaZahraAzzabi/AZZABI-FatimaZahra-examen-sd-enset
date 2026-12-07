package net.fz.beneficiaryservice.events;

import net.fz.commonapi.PersonType;

public record BeneficiaryCreatedEvent(String id, String nom, String prenom, String rib, PersonType typePersonne) {}
