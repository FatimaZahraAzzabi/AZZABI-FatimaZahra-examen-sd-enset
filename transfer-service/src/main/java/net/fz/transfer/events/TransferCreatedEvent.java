package ma.enset.transfer.events;

import java.math.BigDecimal;
import java.util.Date;
import ma.enset.transfer.domain.TransferType;

// java.util.Date (et non Instant) : sérialisé sans module Jackson supplémentaire.
public record TransferCreatedEvent(String id, String beneficiaryId, String sourceRib, BigDecimal amount,
                                   String description, Date date, TransferType type) {}
