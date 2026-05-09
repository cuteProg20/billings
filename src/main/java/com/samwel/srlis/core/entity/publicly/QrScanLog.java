package com.samwel.srlis.core.entity.publicly;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "qr_scan_logs",
       indexes = {
           @Index(name = "idx_qr_licence",   columnList = "licenceNumber"),
           @Index(name = "idx_qr_scanned_at", columnList = "scannedAt")
       })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QrScanLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The licence number that was scanned (TC-PA03-02). */
    @Column(nullable = false)
    private String licenceNumber;

    /** Unique human-readable reference returned to the QR page. */
    @Column(nullable = false, unique = true)
    private String scanRef;

    /** Timestamp of the scan (TC-PA03-02). */
    @Column(nullable = false)
    private LocalDateTime scannedAt;

    /** IP of the scanning device — for audit purposes. */
    private String ipAddress;
}
