package com.samwel.srlis.core.entity.portal;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "announcement_attachments")
@Getter
@Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AnnouncementAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "announcement_id", nullable = false)
    private Announcement announcement;

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false)
    private String fileUrl;
}
