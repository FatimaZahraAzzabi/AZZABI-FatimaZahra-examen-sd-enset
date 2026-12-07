package net.fz.beneficiaryservice.commands;

import net.fz.commonapi.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateBeneficiaryCommand(@TargetAggregateIdentifier String id, String nom, String prenom, String rib, PersonType typePersonne) {}
