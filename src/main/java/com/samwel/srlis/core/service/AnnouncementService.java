package com.samwel.srlis.core.service;

import com.samwel.srlis.core.entity.portal.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface AnnouncementService {

    /** PA-01: Latest N active (non-expired, published) announcements. */
    List<Announcement> findLatestActive(int limit);

    /** PA-05: Paginated active announcements, optional category filter. */
    Page<Announcement> findActive(String category, Pageable pageable);

    /** PA-05: Expired/archived announcements for the archive section. */
    List<Announcement> findArchived(String category);

    /** PA-05 detail: Single published, non-expired record by ID. */
    Optional<Announcement> findPublicById(Long id);

    /** PA-05 filter tabs: distinct category values. */
    List<String> findAllCategories();
}
