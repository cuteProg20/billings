package com.samwel.srlis.actor.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.samwel.srlis.actor.mapper.SurveyorMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.samwel.srlis.actor.dto.SurveyorDTO;
import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.repository.SurveyorRepository;
import com.samwel.srlis.actor.repository.UserRepository;
import com.samwel.srlis.actor.service.SurveyorService;
import com.samwel.srlis.core.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/actors/surveyors")
@RequiredArgsConstructor
@Slf4j
public class SurveyorController {

    private final SurveyorService surveyorService;
    private final SurveyorRepository surveyorRepository;
    private final UserRepository userRepository;
    private final SurveyorMapper  surveyorMapper;

    @GetMapping
    public String listSurveyor(Model model) {
        log.info("listSurveyor");
        boolean isSurveyor = false;
        model.addAttribute("isRegisteredSurveyor", isSurveyor);
        // model.addAttribute("searchTerm", search);
        return "actor/surveyor-registration-list";
    }

    @GetMapping(value = "/lists")
    public String surveyors(
            Model model,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "surveyorId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "") String nationality) {

        log.info("Fetching surveyor list. Search: '{}', Category: '{}', Nationality: '{}'",
                search, category, nationality);

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<SurveyorDTO> surveyorPage = surveyorService.getSurveyors(search, pageable);

        model.addAttribute("surveyors", surveyorPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", surveyorPage.getTotalPages());
        model.addAttribute("totalElements", surveyorPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("searchTerm", search);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedNationality", nationality);

        return "actor/surveyor-list";
    }

    @GetMapping("/register/individual")
    public String registerIndividual(Model model) {
        log.info("Initiating new Individual Professional registration form.");
        Surveyor surveyor = new Surveyor();
        surveyor.setEntityType(Surveyor.EntityType.INDIVIDUAL);

        model.addAttribute("registrationCategories", Surveyor.Category.values());
        return prepareRegistrationForm(model, surveyor, "individual");
    }

    @GetMapping("/register/firm")
    public String registerFirm(Model model, RedirectAttributes redirectAttrs) {
        log.info("Initiating new Firm registration form.");
        boolean isAuthorized = true;
        if (!isAuthorized) {
            log.warn("Unauthorized attempt to access Firm registration.");
            redirectAttrs.addFlashAttribute("error", "Access Denied.");
            return "redirect:/actors/surveyors";
        }

        Surveyor surveyor = new Surveyor();
        surveyor.setEntityType(Surveyor.EntityType.FIRM);
        surveyor.setCategory(Surveyor.Category.FIRM);
        return prepareRegistrationForm(model, surveyor, "firm");
    }

    @PostMapping
    public String registerSurveyor(
            @Valid @ModelAttribute("surveyor") Surveyor surveyor,
            BindingResult result,
            @RequestParam Map<String, MultipartFile> fileMap,
            Authentication authentication,
            RedirectAttributes redirectAttrs,
            Model model) {

        log.info("Received registration request for: {} ({})",
                surveyor.getEntityType(), surveyor.getCategory());

        // 1. Basic JSR-303 Validation (Fields like @NotNull, @Size)
        if (result.hasErrors()) {
            log.warn("Form validation failed: {} errors", result.getErrorCount());
            return prepareRegistrationForm(model, surveyor, surveyor.getEntityType().name().toLowerCase());
        }

        // 2. Business Rule Validation (Files, Category logic)
        List<String> errors = validateSurveyorBusinessRules(surveyor, fileMap);
        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            return prepareRegistrationForm(model, surveyor, surveyor.getEntityType().name().toLowerCase());
        }

        try {
            // 3. Resolve Logged-in User via Spring Security
            if (authentication == null || !authentication.isAuthenticated()) {
                throw new IllegalStateException("User context not found. Please log in.");
            }

            String email = authentication.getName();
            User currentUser = userRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

            Surveyor surveyorSaved = surveyorRepository.findByUser_UserId(currentUser.getUserId()).orElse(null);
            boolean isAvailable = surveyorSaved != null;
            // 4. THE SUPERB HANDOFF
            // This single call handles: Data Normalization, Persistence, File Storage,
            // Application Creation, Invoicing, and Workflow initialization.
            surveyorService.registerSurveyor(surveyor, fileMap, currentUser, isAvailable, surveyorSaved);

            log.info("Registration successful for: {}", email);
            redirectAttrs.addFlashAttribute("success",
                    "Registration successful! Your application is now being processed.");
            return "redirect:/actors/surveyors/success";

        } catch (IllegalStateException | ResourceNotFoundException e) {
            log.error("Validation error during registration: ", e);
            model.addAttribute("error", e.getMessage());
            return prepareRegistrationForm(model, surveyor, surveyor.getEntityType().name().toLowerCase());
        } catch (Exception e) {
            log.error("CRITICAL ERROR during registration: ", e);
            model.addAttribute("error", "System error: " + e.getMessage());
            return prepareRegistrationForm(model, surveyor, surveyor.getEntityType().name().toLowerCase());
        }
    }

    private List<String> validateSurveyorBusinessRules(Surveyor s, Map<String, MultipartFile> files) {
        List<String> errors = new ArrayList<>();
        log.debug("Running business rule validation for category: {}", s.getCategory());

        if (s.getEntityType() == Surveyor.EntityType.FIRM) {
            if (blank(s.getFirmName()))
                errors.add("Firm Name is required.");

            if (s.getNationality() == Surveyor.Nationality.LOCAL) {
                if (isEmpty(files.get("incorporationCert")))
                    errors.add("Certificate of Incorporation is required.");
                if (isEmpty(files.get("cr12Doc")))
                    errors.add("CR12 / BR-8 document is required.");
            } else if (s.getNationality() == Surveyor.Nationality.FOREIGN) {
                if (isEmpty(files.get("foreignRegCert")))
                    errors.add("Foreign Registration Certificate is required.");
                if (isEmpty(files.get("ticCert")))
                    errors.add("TIC Certificate is required.");
            }
        } else {
            switch (s.getCategory()) {
                case STUDENT:
                    if (isEmpty(files.get("transcriptFile")))
                        errors.add("Transcript is required.");
                    break;
                case FOREIGNER:
                    if (isEmpty(files.get("passportFile")))
                        errors.add("Passport bio-data is required.");
                    if (blank(s.getPassportNumber()))
                        errors.add("Passport Number is required.");
                    break;
                default:
                    if (blank(s.getNin()))
                        errors.add("National ID (NID) is required.");
            }
        }
        return errors;
    }

    @GetMapping("/{id}")
    public String viewSurveyorDetails(@PathVariable Long id, Model model) {
        log.info("Viewing surveyor details for ID: {}", id);
        SurveyorDTO surveyor = surveyorService.getSurveyorBySurveyorId(id);

        model.addAttribute("surveyor", surveyor );
        return "actor/surveyor-details";
    }

    // Common boilerplate helpers
    private String prepareRegistrationForm(Model model, Surveyor surveyor, String type) {
        model.addAttribute("surveyor", surveyor);
        model.addAttribute("categories", Surveyor.Category.values());
        model.addAttribute("nationalities", Surveyor.Nationality.values());
        model.addAttribute("employmentStatuses", Surveyor.EmploymentStatus.values());
        return "firm".equalsIgnoreCase(type) ? "actor/firm-registration-form" : "actor/surveyor-registration-form";
    }

    private boolean isEmpty(MultipartFile file) {
        return file == null || file.isEmpty();
    }

    private boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }

    @GetMapping("/success")
    public String success() {
        log.info("Navigating to registration success page.");
        return "actor/surveyor-registration-success";
    }
}