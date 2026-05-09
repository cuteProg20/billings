package com.samwel.srlis.core.service.impl;

import com.samwel.srlis.core.entity.portal.Announcement;
import com.samwel.srlis.core.repository.AnnouncementRepository;
import com.samwel.srlis.core.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    /** PA-01: Returns up to `limit` published, non-expired announcements (TC-PA01-01). */
    @Override
    public List<Announcement> findLatestActive(int limit) {
        return announcementRepository.findLatestActive(LocalDateTime.now(), limit);
    }

    /** PA-05: Paginated active announcements, optional category filter (TC-PA05-01). */
    @Override
    public Page<Announcement> findActive(String category, Pageable pageable) {
        Announcement.AnnouncementCategory cat = parseCategory(category);
        return announcementRepository.findActive(LocalDateTime.now(), cat, pageable);
    }

    /** PA-05: Expired announcements for the archive section. */
    @Override
    public List<Announcement> findArchived(String category) {
        Announcement.AnnouncementCategory cat = parseCategory(category);
        return announcementRepository.findArchived(LocalDateTime.now(), cat);
    }

    /** PA-05 detail: Single non-expired, published announcement. */
    @Override
    public Optional<Announcement> findPublicById(Long id) {
        return announcementRepository.findPublicById(id, LocalDateTime.now());
    }

    /** PA-05 filter tabs. */
    @Override
    public List<String> findAllCategories() {
        return announcementRepository.findAllCategories();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Announcement.AnnouncementCategory parseCategory(String category) {
        if (category == null || category.isBlank()) return null;
        try {
            return Announcement.AnnouncementCategory.valueOf(category.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null; // unknown category treated as "all"
        }
    }
}
