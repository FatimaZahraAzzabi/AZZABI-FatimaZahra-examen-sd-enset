package ma.enset.transfer.commands;

import java.math.BigDecimal;
import java.util.Date;
import ma.enset.transfer.domain.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateTransferCommand(@TargetAggregateIdentifier String id, String beneficiaryId, String sourceRib,
                                    BigDecimal amount, String description, Date date, TransferType type) {}
