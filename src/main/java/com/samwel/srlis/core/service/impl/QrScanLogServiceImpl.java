package com.samwel.srlis.core.service.impl;

import com.samwel.srlis.core.entity.projection.QrScanLogRepository;
import com.samwel.srlis.core.entity.publicly.QrScanLog;
import com.samwel.srlis.core.service.QrScanLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
public class QrScanLogServiceImpl implements QrScanLogService {

    private final QrScanLogRepository qrScanLogRepository;

    /**
     * Running counter used to build the human-readable scan reference.
     * Seeded from the current row count on first use so references stay
     * monotonically increasing across restarts.
     */
    private final AtomicLong counter = new AtomicLong(-1);

    /**
     * PA-03: Persist a scan log entry and return a unique scan reference (TC-PA03-02).
     * Every QR page hit calls this method regardless of whether the licence was found.
     */
    @Override
    @Transactional
    public String log(String licenceNumber, String ipAddress) {
        // Lazy-seed the counter from DB on the very first call
        if (counter.get() < 0) {
            counter.set(qrScanLogRepository.count());
        }

        String scanRef = buildScanRef(counter.incrementAndGet());

        QrScanLog entry = QrScanLog.builder()
                .licenceNumber(licenceNumber)
                .scanRef(scanRef)
                .scannedAt(LocalDateTime.now())
                .ipAddress(ipAddress)
                .build();

        qrScanLogRepository.save(entry);
        return scanRef;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Produces references like "SCN-20250101-000042".
     * Date prefix keeps them sortable; zero-padded sequence avoids guessability.
     */
    private String buildScanRef(long seq) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("SCN-%s-%06d", date, seq);
    }
}
