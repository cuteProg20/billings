package com.samwel.srlis.core.entity.publicly;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "forms")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Form {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String category;

    /** Publicly accessible download URL or path. */
    @Column(nullable = false)
    private String fileUrl;

    /** Human-readable size label e.g. "128 KB". */
    private String fileSize;

    /** false = draft — hidden from public API (TC-PA04-01). */
    @Column(nullable = false)
    private boolean published;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() { this.createdAt = LocalDateTime.now(); }

    @PreUpdate
    void onUpdate() { this.updatedAt = LocalDateTime.now(); }
}
