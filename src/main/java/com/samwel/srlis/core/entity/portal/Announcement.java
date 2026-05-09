package com.samwel.srlis.core.entity.portal;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;



@Entity
@Table(name = "announcements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    /** Plain-text excerpt shown in list views. */
    @Column(columnDefinition = "TEXT")
    private String summary;

    /** Rich HTML stored from admin editor — rendered with th:utext. */
    @Column(columnDefinition = "LONGTEXT")
    private String content;

    /** GENERAL | URGENT | TENDER | CPD */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnnouncementCategory category;

    @Column(nullable = false)
    private LocalDateTime publishedAt;

    /** null = never expires. TC-PA05-01: records where expiryDate < NOW() excluded. */
    private LocalDateTime expiryDate;

    /** false = draft — not returned by public API. */
    @Column(nullable = false)
    private boolean published;

    @OneToMany(mappedBy = "announcement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AnnouncementAttachment> attachments = new ArrayList<>();

    public enum AnnouncementCategory {
        GENERAL, URGENT, TENDER, CPD
    }
}
