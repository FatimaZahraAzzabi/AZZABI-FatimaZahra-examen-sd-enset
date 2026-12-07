package net.fz.transfer.query;

import java.util.List;
import net.fz.transfer.domain.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<TransferEntity, String> {
    List<TransferEntity> findByStatus(TransferStatus status);

    List<TransferEntity> findByBeneficiaryId(String beneficiaryId);
}
