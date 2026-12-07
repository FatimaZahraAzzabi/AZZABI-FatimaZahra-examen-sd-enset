package net.fz.transfer.query;

import java.math.BigDecimal;
import java.util.Date;
import net.fz.transfer.domain.TransferStatus;
import net.fz.transfer.domain.TransferType;

public record TransferView(String id, String beneficiaryId, String sourceRib, BigDecimal amount, String description,
                           Date date, TransferType type, TransferStatus status, String rejectionReason) {}
