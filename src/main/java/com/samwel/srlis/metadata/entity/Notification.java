package com.samwel.srlis.metadata.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "notification")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Notification {

    // --- Static Nested Enum for Type Safety ---

    public enum NotificationType {
        LICENSE_EXPIRY,
        APPLICATION_UPDATE,
        PAYMENT_RECEIPT,
        ANNOUNCEMENT,
        SYSTEM_ALERT
    }

    // --- Entity Fields ---

    @Id
    private UUID id;

    // // --- Relationships to Recipient (Either User OR SurveyorProfile) ---

    // // Recipient User (e.g., system admin receiving an alert)
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "recipient_user_id")
    // private User recipientUser;

    // // Recipient Surveyor Profile (e.g., surveyor receiving profile-specific
    // updates)
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "recipient_profile_id")
    // private SurveyorProfile recipientProfile;

    // FIX: Using Enum for type
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private NotificationType type;

    @Lob
    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "link", length = 255)
    private String link;

    @Column(name = "sent_at")
    private OffsetDateTime sentAt; // Typically set manually or in service layer

    @Column(name = "read_at")
    private OffsetDateTime readAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
}