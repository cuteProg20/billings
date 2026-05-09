package com.samwel.srlis.compliance.entity;

import com.samwel.srlis.core.entity.AuditableEntity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.LocalDateTime;

/**
 * JPA lifecycle listener that auto-populates createdAt / updatedAt
 * on every entity that extends {@link AuditableEntity}.
 *
 * Attach with:  @EntityListeners(AuditableEntityListener.class)
 */
public class AuditableEntityListener {

    @PrePersist
    public void onPrePersist(AuditableEntity entity) {
        LocalDateTime now = LocalDateTime.now();
        if (entity.getCreatedAt() == null) entity.setCreatedAt(now);
        if (entity.getUpdatedAt() == null) entity.setUpdatedAt(now);
    }

    @PreUpdate
    public void onPreUpdate(AuditableEntity entity) {
        entity.setUpdatedAt(LocalDateTime.now());
    }
}
