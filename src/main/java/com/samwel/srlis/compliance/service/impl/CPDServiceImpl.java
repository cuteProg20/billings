package com.samwel.srlis.compliance.service.impl;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import com.samwel.srlis.actor.repository.SurveyorRepository;
import com.samwel.srlis.actor.repository.UserRepository;
import com.samwel.srlis.compliance.dto.CPDProgressDto;
import com.samwel.srlis.compliance.dto.CPDRecordDto;
import com.samwel.srlis.compliance.entity.workflow.CPDRecord;
import com.samwel.srlis.compliance.mapper.CPDRecordMapper;
import com.samwel.srlis.compliance.repository.CPDRecordRepository;
import com.samwel.srlis.compliance.service.CPDService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CPDServiceImpl implements CPDService {

    private static final int ANNUAL_POINTS_REQUIRED = 20;

    private final CPDRecordRepository cpdRecordRepository;
    private final SurveyorRepository  surveyorRepository;
    private final UserRepository      userRepository;
    private final CPDRecordMapper     mapper;

    // ── CM-02: Submit ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public CPDRecordDto submit(CPDRecordDto dto, Long submittedByUserId) {
        if (dto.getEvidenceUrl() == null || dto.getEvidenceUrl().isBlank()) {
            throw new IllegalArgumentException("Supporting document URL is required (TC-CM02-01)");
        }

        Surveyor surveyor = surveyorRepository.findById(dto.getSurveyorId())
                .orElseThrow(() -> new EntityNotFoundException("Surveyor not found: " + dto.getSurveyorId()));

        CPDRecord entity = mapper.toEntity(dto);
        entity.setSurveyor(surveyor);
        entity.setApprovalStatus(CPDRecord.ApprovalStatus.PENDING);

        log.info("CPD activity submitted by surveyor {}", surveyor.getSurveyorId());
        return mapper.toDto(cpdRecordRepository.save(entity));
    }

    // ── CM-02: Review ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public CPDRecordDto review(Long recordId, CPDRecord.ApprovalStatus decision, Long reviewerUserId) {
        if (decision == CPDRecord.ApprovalStatus.PENDING) {
            throw new IllegalArgumentException("Decision must be APPROVED or REJECTED");
        }
        CPDRecord entity = findRecord(recordId);
        if (entity.getApprovalStatus() != CPDRecord.ApprovalStatus.PENDING) {
            throw new IllegalStateException("Record is no longer PENDING");
        }

        User reviewer = userRepository.findById(reviewerUserId)
                .orElseThrow(() -> new EntityNotFoundException("Reviewer not found: " + reviewerUserId));

        entity.setApprovalStatus(decision);
        entity.setApprovedBy(reviewer);
        entity.setApprovedAt(LocalDateTime.now());

        log.info("CPD record {} {} by {}", recordId, decision, reviewerUserId);
        return mapper.toDto(cpdRecordRepository.save(entity));
    }

    // ── CM-01: Progress ───────────────────────────────────────────────────────

    @Override
    public CPDProgressDto getProgress(Long surveyorId, int year) {
        Surveyor surveyor = surveyorRepository.findById(surveyorId)
                .orElseThrow(() -> new EntityNotFoundException("Surveyor not found: " + surveyorId));

        int completed = cpdRecordRepository.sumApprovedPointsByYear(surveyorId, year);
        int pending   = cpdRecordRepository.sumPendingPointsByYear(surveyorId, year);
        double pct    = Math.min(100.0, Math.round((completed * 100.0 / ANNUAL_POINTS_REQUIRED) * 10.0) / 10.0);
        int daysLeft  = (int) LocalDate.now().until(LocalDate.of(year, 12, 31),
                            java.time.temporal.ChronoUnit.DAYS);

        return CPDProgressDto.builder()
                .surveyorId(surveyorId)
                .surveyorFullName(surveyor.getFullName())
                .year(year)
                .hoursRequired(ANNUAL_POINTS_REQUIRED)
                .hoursCompleted(completed)
                .hoursPending(pending)
                .completionPercentage(pct)
                .isCompliant(completed >= ANNUAL_POINTS_REQUIRED)
                .daysUntilDeadline(Math.max(0, daysLeft))
                .build();
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    @Override
    public CPDRecordDto findById(Long id) {
        return mapper.toDto(findRecord(id));
    }

    @Override
    public Page<CPDRecordDto> listBySurveyor(Long surveyorId, Pageable pageable) {
        return cpdRecordRepository.findBySurveyor_SurveyorId(surveyorId, pageable).map(mapper::toDto);
    }

    @Override
    public Page<CPDRecordDto> listPending(Pageable pageable) {
        return cpdRecordRepository.findByApprovalStatus(CPDRecord.ApprovalStatus.PENDING, pageable).map(mapper::toDto);
    }

    @Override
    public List<Long> runComplianceCheck(int year) {
        List<Long> ids = cpdRecordRepository.findNonCompliantSurveyorIds(year, ANNUAL_POINTS_REQUIRED);
        log.info("Compliance check {}: {} non-compliant", year, ids.size());
        return ids;
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private CPDRecord findRecord(Long id) {
        return cpdRecordRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("CPD record not found: " + id));
    }
}
