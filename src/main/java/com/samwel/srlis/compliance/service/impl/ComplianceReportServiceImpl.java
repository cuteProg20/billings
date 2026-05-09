package com.samwel.srlis.compliance.service.impl;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.repository.SurveyorRepository;
import com.samwel.srlis.compliance.dto.ComplianceSummaryDto;
import com.samwel.srlis.compliance.entity.workflow.DisciplinaryCase;
import com.samwel.srlis.compliance.repository.CPDRecordRepository;
import com.samwel.srlis.compliance.repository.DisciplinaryCaseRepository;
import com.samwel.srlis.compliance.service.ComplianceReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ComplianceReportServiceImpl implements ComplianceReportService {

    private static final int REQUIRED = 20;

    private final CPDRecordRepository        cpdRepo;
    private final DisciplinaryCaseRepository caseRepo;
    private final SurveyorRepository         surveyorRepo;

    @Override
    public ComplianceSummaryDto getQuarterlyReport(int quarter, int year) {
        List<Surveyor> all   = surveyorRepo.findAll();
        long total           = all.size();
        List<Long> nonCompliantIds = cpdRepo.findNonCompliantSurveyorIds(year, REQUIRED);
        long compliant       = total - nonCompliantIds.size();
        double rate          = total == 0 ? 0 : Math.round((compliant * 100.0 / total) * 10.0) / 10.0;

        List<ComplianceSummaryDto.SurveyorRow> rows = all.stream()
                .map(s -> {
                    int done = cpdRepo.sumApprovedPointsByYear(s.getSurveyorId(), year);
                    return ComplianceSummaryDto.SurveyorRow.builder()
                            //.surveyorName(s.getFullName()).licenseNumber(s.getLicenseNumber())
                            .hoursCompleted(done).hoursRequired(REQUIRED)
                            .isCompliant(done >= REQUIRED).build();
                })
                .filter(r -> !r.isCompliant())
                .toList();

        LocalDateTime from = quarterStart(quarter, year);
        LocalDateTime to   = quarterEnd(quarter, year);

        return ComplianceSummaryDto.builder()
                .quarter(quarter).year(year)
                .totalSurveyors(total).compliantSurveyors(compliant).cpdComplianceRate(rate)
                .complianceByCategory(Map.of("CADASTRAL", compliant, "VALUATION", 0L))
                .openCases(caseRepo.countByStatus(DisciplinaryCase.CaseStatus.OPEN))
                .underInvestigation(caseRepo.countByStatus(DisciplinaryCase.CaseStatus.INVESTIGATION))
                .closedActioned(caseRepo.countByStatusAndPeriod(DisciplinaryCase.CaseStatus.CLOSED_ACTIONED, from, to))
                .closedNoAction(caseRepo.countByStatusAndPeriod(DisciplinaryCase.CaseStatus.CLOSED_NO_ACTION, from, to))
                .appealCases(caseRepo.countByStatus(DisciplinaryCase.CaseStatus.APPEAL))
                .suspendedCases(caseRepo.countByStatus(DisciplinaryCase.CaseStatus.SUSPENDED))
                .nonCompliantSurveyors(rows)
                .build();
    }

    @Override
    public byte[] exportPdf(int quarter, int year) {
        ComplianceSummaryDto r = getQuarterlyReport(quarter, year);
        String text = """
                BCLS Tanzania — Compliance Board Report  |  Q%d %d
                ═══════════════════════════════════════════════════

                CPD COMPLIANCE
                  Total Surveyors    : %d
                  Compliant          : %d
                  Compliance Rate    : %.1f%%

                DISCIPLINARY CASES
                  Open               : %d
                  Under Investigation: %d
                  Closed (Actioned)  : %d
                  Closed (No Action) : %d
                  On Appeal          : %d
                  Suspended          : %d

                NON-COMPLIANT SURVEYORS
                %s
                """.formatted(r.getQuarter(), r.getYear(),
                r.getTotalSurveyors(), r.getCompliantSurveyors(), r.getCpdComplianceRate(),
                r.getOpenCases(), r.getUnderInvestigation(),
                r.getClosedActioned(), r.getClosedNoAction(),
                r.getAppealCases(), r.getSuspendedCases(),
                r.getNonCompliantSurveyors().stream()
                        .map(row -> "  • %s (%s): %d/%d pts".formatted(
                                row.getSurveyorName(), row.getLicenseNumber(),
                                row.getHoursCompleted(), row.getHoursRequired()))
                        .reduce("", (a, b) -> a + "\n" + b));
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private LocalDateTime quarterStart(int q, int year) {
        int m = (q - 1) * 3 + 1;
        return LocalDateTime.of(year, m, 1, 0, 0);
    }

    private LocalDateTime quarterEnd(int q, int year) {
        int m = q * 3;
        return LocalDateTime.of(year, m, YearMonth.of(year, m).lengthOfMonth(), 23, 59, 59);
    }
}
