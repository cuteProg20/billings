package com.samwel.srlis.compliance.scheduler;

import com.samwel.srlis.compliance.service.CPDService;
import com.samwel.srlis.compliance.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * CM-03: Monthly cron flags non-compliant surveyors.
 * CM-07: Sends reminders at 90, 30, 7 days before the annual CPD deadline.
 * TC-CM03-01/02 · TC-CM07-01/02
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CPDComplianceScheduler {

    private final CPDService          cpdService;
    private final NotificationService notificationService;

    /** CM-03: 1st of every month at 06:00. */
    @Scheduled(cron = "0 0 6 1 * *")
    public void runMonthlyComplianceCheck() {
        int year = Year.now().getValue();
        log.info("[CPD-CRON] Monthly compliance check — year {}", year);
        List<Long> nonCompliant = cpdService.runComplianceCheck(year);
        log.info("[CPD-CRON] Non-compliant surveyors flagged: {}", nonCompliant.size());
    }

    /** CM-07: Daily at 07:00 — fires only at the three trigger windows. */
    @Scheduled(cron = "0 0 7 * * *")
    public void sendCPDReminders() {
        LocalDate today    = LocalDate.now();
        LocalDate deadline = LocalDate.of(today.getYear(), 12, 31);
        long daysLeft      = ChronoUnit.DAYS.between(today, deadline);

        if (daysLeft == 90 || daysLeft == 30 || daysLeft == 7) {
            log.info("[CPD-CRON] Sending CPD reminders — {} days before deadline", daysLeft);
            // TC-CM07-02: excludes compliant surveyors internally
            notificationService.sendBulkCPDReminders(daysLeft, today.getYear());
        }
    }
}
