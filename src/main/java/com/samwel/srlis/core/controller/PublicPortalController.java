package com.samwel.srlis.core.controller;


import com.samwel.srlis.core.entity.portal.Announcement;
import com.samwel.srlis.core.entity.publicly.FaqItem;
import com.samwel.srlis.core.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/public")
@RequiredArgsConstructor
public class PublicPortalController {

    private final AnnouncementService announcementService;
    private final SurveyorVerifyService surveyorVerifyService;
    private final FormService formService;
    private final FaqService faqService;
    private final QrScanLogService qrScanLogService;
    private final RateLimiterService    rateLimiterService;

    // ── PA-01 Homepage ────────────────────────────────────────────────────────
    @GetMapping
    public String home(Model model) {
        model.addAttribute("announcements", announcementService.findLatestActive(5));
        model.addAttribute("title", "Home");
        return "public/index";
    }

    // ── PA-02 Surveyor search ─────────────────────────────────────────────────
    @GetMapping("verify")
    public String verify(
            @RequestParam(required = false) String query,
            @RequestHeader(value = "X-Forwarded-For", defaultValue = "unknown") String ip,
            Model model) {

        model.addAttribute("title", "Verify a Surveyor");
        model.addAttribute("query", query);

        if (query != null && !query.isBlank()) {
            if (rateLimiterService.isLimitExceeded(ip, "verify", 30)) {   // TC-PA02-03
                model.addAttribute("rateLimitExceeded", true);
                model.addAttribute("results", List.of());
                return "public/verify";
            }
            model.addAttribute("results", surveyorVerifyService.search(query.trim()));
        }

        return "public/verify";
    }

    // ── PA-03 QR scan ─────────────────────────────────────────────────────────
    /**
     * Path variable renamed to {licenseNumber} — matches License.licenseNumber
     * (US spelling "license", not "licence").
     */
    @GetMapping("verify/{licenseNumber}")
    public String verifyQr(
            @PathVariable String licenseNumber,
            @RequestHeader(value = "X-Forwarded-For", defaultValue = "unknown") String ip,
            Model model) {

        // Live DB hit — not cached (TC-PA03-01)
        var surveyor = surveyorVerifyService.findByLicenseNumber(licenseNumber);

        // Log every scan (TC-PA03-02)
        String scanRef = qrScanLogService.log(licenseNumber, ip);

        model.addAttribute("surveyor",      surveyor);
        model.addAttribute("licenseNumber", licenseNumber);
        model.addAttribute("scanRef",       scanRef);
        model.addAttribute("verifiedAt",    LocalDateTime.now());
        model.addAttribute("title",         "Verify Licence");

        return "public/verify-qr";
    }

    // ── PA-04 Forms ───────────────────────────────────────────────────────────
    @GetMapping("forms")
    public String forms(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            Model model) {

        model.addAttribute("forms",          formService.findPublished(q, category));
        model.addAttribute("categories",     formService.findAllCategories());
        model.addAttribute("searchQuery",    q);
        model.addAttribute("activeCategory", category);
        model.addAttribute("title",          "Forms & Downloads");
        return "public/forms";
    }

    // ── PA-05 Announcements ───────────────────────────────────────────────────
    @GetMapping("announcements")
    public String announcements(
            @RequestParam(defaultValue = "0")  int    page,
            @RequestParam(defaultValue = "10") int    size,
            @RequestParam(required = false)    String category,
            Model model) {

        PageRequest pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "publishedAt"));

        Page<Announcement> result = announcementService.findActive(category, pageable);

        model.addAttribute("announcements",         result.getContent());
        model.addAttribute("archivedAnnouncements", announcementService.findArchived(category));
        model.addAttribute("categories",            announcementService.findAllCategories());
        model.addAttribute("activeCategory",        category);
        model.addAttribute("currentPage",           result.getNumber());
        model.addAttribute("totalPages",            result.getTotalPages());
        model.addAttribute("title",                 "Notices & Announcements");
        return "public/announcements";
    }

    @GetMapping("announcements/{id}")
    public String announcementDetail(@PathVariable Long id, Model model) {
        Announcement ann = announcementService.findPublicById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("announcement",        ann);
        model.addAttribute("title",               ann.getTitle());
        model.addAttribute("breadcrumbParent",    "Notices");
        model.addAttribute("breadcrumbParentUrl", "/announcements");
        return "public/announcement-detail";
    }

    // ── PA-06 FAQ ─────────────────────────────────────────────────────────────
    @GetMapping("faq")
    public String faq(Model model) {
        Map<String, List<FaqItem>> faqGroups = faqService.findGroupedByCategory();
        model.addAttribute("faqGroups", faqGroups);
        model.addAttribute("title",     "FAQ & Help");
        return "public/faq";
    }
}