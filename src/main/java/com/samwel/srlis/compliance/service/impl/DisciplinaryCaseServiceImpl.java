package com.samwel.srlis.compliance.service.impl;

import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.repository.SurveyorRepository;
import com.samwel.srlis.actor.repository.UserRepository;
import com.samwel.srlis.compliance.dto.CaseDocumentDto;
import com.samwel.srlis.compliance.dto.CaseOutcomeDto;
import com.samwel.srlis.compliance.dto.DisciplinaryCaseDto;
import com.samwel.srlis.compliance.entity.CaseOutcome;
import com.samwel.srlis.compliance.entity.workflow.CaseDocument;
import com.samwel.srlis.compliance.entity.workflow.DisciplinaryCase;
import com.samwel.srlis.compliance.mapper.DisciplinaryCaseMapper;
import com.samwel.srlis.compliance.repository.CaseDocumentRepository;
import com.samwel.srlis.compliance.repository.CaseOutcomeRepository;
import com.samwel.srlis.compliance.repository.DisciplinaryCaseRepository;
import com.samwel.srlis.compliance.service.DisciplinaryCaseService;
import com.samwel.srlis.compliance.service.NotificationService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class DisciplinaryCaseServiceImpl implements DisciplinaryCaseService {

    private static final Map<DisciplinaryCase.CaseStatus, Set<DisciplinaryCase.CaseStatus>> ALLOWED = Map.of(
            DisciplinaryCase.CaseStatus.OPEN,             EnumSet.of(DisciplinaryCase.CaseStatus.INVESTIGATION, DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION),
            DisciplinaryCase.CaseStatus.INVESTIGATION,    EnumSet.of(DisciplinaryCase.CaseStatus.CLOSED_ACTIONED, DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION, DisciplinaryCase.CaseStatus.SUSPENDED),
            DisciplinaryCase.CaseStatus.SUSPENDED,        EnumSet.of(DisciplinaryCase.CaseStatus.APPEAL, DisciplinaryCase.CaseStatus.CLOSED_ACTIONED),
            DisciplinaryCase.CaseStatus.APPEAL,           EnumSet.of(DisciplinaryCase.CaseStatus.CLOSED_ACTIONED, DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION),
            DisciplinaryCase.CaseStatus.CLOSED_ACTIONED,  EnumSet.noneOf(DisciplinaryCase.CaseStatus.class),
            DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION, EnumSet.noneOf(DisciplinaryCase.CaseStatus.class)
    );

    private static final Set<String> CLOSING_ROLES = Set.of("ADMIN", "SENIOR_STAFF");

    private final DisciplinaryCaseRepository caseRepository;
    private final CaseDocumentRepository     documentRepository;
    private final CaseOutcomeRepository      outcomeRepository;
    private final SurveyorRepository         surveyorRepository;
    private final UserRepository             userRepository;
    private final DisciplinaryCaseMapper     mapper;
    private final NotificationService        notificationService;

    @Override
    @Transactional
    public DisciplinaryCaseDto openCase(DisciplinaryCaseDto dto, Long createdByUserId) {
        var surveyor = surveyorRepository.findById(dto.getSurveyorId())
                .orElseThrow(() -> new EntityNotFoundException("Surveyor not found: " + dto.getSurveyorId()));

        DisciplinaryCase entity = mapper.toEntity(dto);
        entity.setSurveyor(surveyor);
        entity.setCaseNumber(generateCaseNumber());
        entity.setStatus(DisciplinaryCase.CaseStatus.OPEN);
        entity.setOpenedAt(LocalDateTime.now());
        entity.setCreatedBy(userRef(createdByUserId));

        DisciplinaryCase saved = caseRepository.save(entity);
        log.info("Case opened: {} for surveyor {}", saved.getCaseNumber(), surveyor.getSurveyorId());
        return enrich(mapper.toDto(saved), saved.getDisciplinaryCaseId());
    }

    @Override
    public DisciplinaryCaseDto findById(Long caseId) {
        return enrich(mapper.toDto(getCase(caseId)), caseId);
    }

    @Override
    public Page<DisciplinaryCaseDto> list(DisciplinaryCase.CaseStatus status, Pageable pageable) {
        Page<DisciplinaryCase> page = status != null
                ? caseRepository.findByStatus(status, pageable)
                : caseRepository.findAll(pageable);
        return page.map(c -> enrich(mapper.toDto(c), c.getDisciplinaryCaseId()));
    }

    @Override
    @Transactional
    public DisciplinaryCaseDto transition(Long caseId, DisciplinaryCase.CaseStatus target, String note, Long actorUserId) {
        DisciplinaryCase entity = getCase(caseId);

        Set<DisciplinaryCase.CaseStatus> allowed = ALLOWED.getOrDefault(entity.getStatus(), Set.of());
        if (!allowed.contains(target)) {
            throw new IllegalStateException(
                    "Invalid transition %s → %s (TC-CM04-01)".formatted(entity.getStatus(), target));
        }

        boolean isClosing = target == DisciplinaryCase.CaseStatus.CLOSED_ACTIONED || target == DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION;
        if (isClosing) {
            User actor = userRepository.findById(actorUserId)
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + actorUserId));
            boolean hasRole = actor.getUserRoles().stream().anyMatch(r -> CLOSING_ROLES.contains(r.getRole().getName()));
            if (!hasRole) throw new AccessDeniedException("Only ADMIN or SENIOR_STAFF can close a case (TC-CM04-02)");
            entity.setClosedAt(LocalDateTime.now());
        }

        entity.setStatus(target);
        if (note != null && !note.isBlank()) {
            entity.setActionsTaken(
                    (entity.getActionsTaken() == null ? "" : entity.getActionsTaken() + "\n") + note);
        }

        log.info("Case {} → {} by {}", entity.getCaseNumber(), target, actorUserId);
        return enrich(mapper.toDto(caseRepository.save(entity)), caseId);
    }

    @Override
    @Transactional
    public CaseDocumentDto attachDocument(Long caseId, CaseDocumentDto dto, Long uploadedByUserId) {
        DisciplinaryCase caseEntity = getCase(caseId);

        CaseDocument doc = mapper.toDocumentEntity(dto);
        doc.setDisciplinaryCase(caseEntity);
        doc.setUploadedBy(userRef(uploadedByUserId));
        doc.setUploadedAt(LocalDateTime.now());

        CaseDocument saved = documentRepository.save(doc);
        log.info("Document {} attached to case {}", saved.getFilename(), caseEntity.getCaseNumber());
        return mapper.toDocumentDto(saved);
    }

    @Override
    @Transactional
    public CaseOutcomeDto recordOutcome(Long caseId, CaseOutcomeDto dto, Long actorUserId) {
        DisciplinaryCase entity = getCase(caseId);

        if (entity.getStatus() == DisciplinaryCase.CaseStatus.CLOSED_ACTIONED || entity.getStatus() == DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION) {
            throw new IllegalStateException("Cannot record outcome on a closed case (TC-CM08-02)");
        }

        // TC-CM08-03: auto-calculate appeal window
        if (dto.getAppealWindowEnd() == null) {
            dto.setAppealWindowEnd(LocalDate.now().plusDays(30));
        }

        CaseOutcome outcome = mapper.toOutcomeEntity(dto);
        outcome.setDisciplinaryCase(entity);
        outcome.setRecordedBy(userRef(actorUserId));

        CaseOutcome saved = outcomeRepository.save(outcome);

        // TC-CM08-01: auto-suspend if penalty requires it
        if (dto.isTriggersSuspension()) {
            transition(caseId, DisciplinaryCase.CaseStatus.SUSPENDED, "Auto-suspension from case outcome", actorUserId);
            notificationService.sendSuspensionNotice(
                    entity.getSurveyor().getSurveyorId(), entity.getCaseNumber(), dto.getDecisionType());
        }

        return mapper.toOutcomeDto(saved);
    }

    @Override
    public CaseOutcomeDto getOutcome(Long caseId) {
        return outcomeRepository.findByDisciplinaryCase_DisciplinaryCaseId(caseId)
                .map(mapper::toOutcomeDto)
                .orElseThrow(() -> new EntityNotFoundException("No outcome for case: " + caseId));
    }

    @Override
    public Map<DisciplinaryCase.CaseStatus, Long> statusCounts() {
        return caseRepository.countByStatusGrouped().stream()
                .collect(Collectors.toMap(
                        DisciplinaryCaseRepository.StatusCountProjection::getStatus,
                        DisciplinaryCaseRepository.StatusCountProjection::getTotal));
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private DisciplinaryCase getCase(Long id) {
        return caseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Case not found: " + id));
    }

    private DisciplinaryCaseDto enrich(DisciplinaryCaseDto dto, Long caseId) {
        outcomeRepository.findByDisciplinaryCase_DisciplinaryCaseId(caseId)
                .ifPresent(o -> dto.setOutcome(mapper.toOutcomeDto(o)));
        return dto;
    }

    private String generateCaseNumber() {
        return "DC-%d-%05d".formatted(Year.now().getValue(), (int)(Math.random() * 99999) + 1);
    }

    private User userRef(Long id) {
        var u = new User();
        u.setUserId(id);
        return u;
    }
}
