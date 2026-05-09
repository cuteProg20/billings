package com.samwel.srlis.core.repository;

import com.samwel.srlis.core.entity.portal.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    /**
     * PA-01: Latest N active announcements (TC-PA01-01).
     * Active = published AND (expiryDate is null OR expiryDate > now).
     */
    @Query("""
           SELECT a FROM Announcement a
           WHERE a.published = true
             AND (a.expiryDate IS NULL OR a.expiryDate > :now)
           ORDER BY a.publishedAt DESC
           LIMIT :limit
           """)
    List<Announcement> findLatestActive(@Param("now") LocalDateTime now,
                                        @Param("limit") int limit);

    /**
     * PA-05: Paginated active announcements, optionally filtered by category (TC-PA05-01).
     */
    @Query("""
           SELECT a FROM Announcement a
           WHERE a.published = true
             AND (a.expiryDate IS NULL OR a.expiryDate > :now)
             AND (:category IS NULL OR a.category = :category)
           ORDER BY a.publishedAt DESC
           """)
    Page<Announcement> findActive(@Param("now") LocalDateTime now,
                                  @Param("category") Announcement.AnnouncementCategory category,
                                  Pageable pageable);

    /**
     * PA-05: Archived (expired or unpublished) announcements for the archive section.
     */
    @Query("""
           SELECT a FROM Announcement a
           WHERE a.published = true
             AND a.expiryDate IS NOT NULL
             AND a.expiryDate <= :now
             AND (:category IS NULL OR a.category = :category)
           ORDER BY a.publishedAt DESC
           """)
    List<Announcement> findArchived(@Param("now") LocalDateTime now,
                                    @Param("category") Announcement.AnnouncementCategory category);

    /**
     * PA-05 detail: Only return published, non-expired record to the public.
     */
    @Query("""
           SELECT a FROM Announcement a
           WHERE a.id = :id
             AND a.published = true
             AND (a.expiryDate IS NULL OR a.expiryDate > :now)
           """)
    Optional<Announcement> findPublicById(@Param("id") Long id,
                                          @Param("now") LocalDateTime now);

    /** Distinct category values for the tab filter. */
    @Query("SELECT DISTINCT CAST(a.category AS string) FROM Announcement a WHERE a.published = true")
    List<String> findAllCategories();
}
