package com.samwel.srlis.core.entity.projection;

import com.samwel.srlis.core.entity.publicly.QrScanLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QrScanLogRepository extends JpaRepository<QrScanLog, Long> {
    // All needed operations are provided by JpaRepository (save, findAll, etc.)
    // Reporting queries can be added here when the report module needs them.
}
