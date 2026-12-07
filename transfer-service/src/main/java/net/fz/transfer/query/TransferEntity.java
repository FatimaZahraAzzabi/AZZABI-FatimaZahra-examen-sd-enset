package net.fz.transfer.query;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;
import net.fz.transfer.domain.TransferStatus;
import net.fz.transfer.domain.TransferType;

/** Modèle de lecture (H2), alimenté uniquement par les événements. */
@Entity
@Table(name = "transfers")
public class TransferEntity {

    @Id
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    @Temporal(TemporalType.TIMESTAMP)
    private Date date;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
    private String rejectionReason;

    protected TransferEntity() {}

    public TransferEntity(String id, String beneficiaryId, String sourceRib, BigDecimal amount,
                          String description, Date date, TransferType type) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.type = type;
        this.status = TransferStatus.PENDING;
    }

    public void setStatus(TransferStatus status) {
        this.status = status;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public TransferView toView() {
        return new TransferView(id, beneficiaryId, sourceRib, amount, description, date, type, status, rejectionReason);
    }
}
