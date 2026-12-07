package ma.enset.beneficiary.commands;

import ma.enset.common.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateBeneficiaryCommand(@TargetAggregateIdentifier String id, String nom, String prenom, String rib, PersonType typePersonne) {}
