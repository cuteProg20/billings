package com.samwel.srlis.compliance.service.impl;

import com.samwel.srlis.actor.repository.SurveyorRepository;
import com.samwel.srlis.compliance.service.CPDService;
import com.samwel.srlis.compliance.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {


    private final SurveyorRepository  surveyorRepository;
    private final CPDService cpdService;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public NotificationServiceImpl(SurveyorRepository surveyorRepository, CPDService cpdService) {
        this.surveyorRepository = surveyorRepository;
        this.cpdService = cpdService;
    }

    // ── CM-07: CPD reminder (TC-CM07-01, TC-CM07-02) ─────────────────────────

    @Override
    public void sendCPDReminder(Long surveyorId, long daysRemaining, int pointsShort) {
        surveyorRepository.findById(surveyorId).ifPresent(surveyor -> {
            String subject = "CPD Reminder — %d days left to meet your annual requirement".formatted(daysRemaining);
            String body = """
                    Dear %s,

                    This is a reminder that your annual CPD deadline is in %d day(s).

                    You still need %d point(s) to meet the requirement of 20 points for 2025.

                    Please log in to the SRLIS portal to submit outstanding CPD activities.

                    Regards,
                    BCLS Tanzania — Compliance Team
                    """.formatted(surveyor.getFullName(), daysRemaining, pointsShort);

            sendEmail(surveyor.getEmail(), subject, body);
            log.info("[NOTIFY] CPD reminder sent to {} ({} days remaining, {} pts short)",
                    surveyor.getFullName(), daysRemaining, pointsShort);
        });
    }

    @Override
    public void sendBulkCPDReminders(long daysRemaining, int year) {
        // TC-CM07-02: runComplianceCheck already excludes compliant surveyors
        List<Long> nonCompliantIds = cpdService.runComplianceCheck(year);
        log.info("[NOTIFY] Sending CPD reminders to {} non-compliant surveyors ({} days remaining)",
                nonCompliantIds.size(), daysRemaining);

        nonCompliantIds.forEach(id -> {
            var progress = cpdService.getProgress(id, year);
            int pointsShort = Math.max(0, progress.getHoursRequired() - progress.getHoursCompleted());
            sendCPDReminder(id, daysRemaining, pointsShort);
        });
    }

    // ── Suspension notice (TC-CM08-01) ────────────────────────────────────────

    @Override
    public void sendSuspensionNotice(Long surveyorId, String caseNumber, String decisionType) {
        surveyorRepository.findById(surveyorId).ifPresent(surveyor -> {
            String subject = "NOTICE: Your surveyor license has been suspended — Case %s".formatted(caseNumber);
            String body = """
                    Dear %s,

                    Following the outcome of disciplinary case %s, your surveyor license
                    has been suspended with effect from today.

                    Decision type: %s

                    You have a 30-day window to lodge an appeal via the SRLIS portal.

                    Regards,
                    BCLS Tanzania — Disciplinary Committee
                    """.formatted(surveyor.getFullName(), caseNumber, decisionType);

            sendEmail(surveyor.getEmail(), subject, body);
            log.info("[NOTIFY] Suspension notice sent to {} for case {}", surveyor.getFullName(), caseNumber);
        });
    }

    // ── Staff: pending CPD notification ──────────────────────────────────────

    @Override
    public void notifyStaffPendingCPD(Long recordId, String surveyorName) {
        // In a full implementation this would lookup staff email from config or DB
        log.info("[NOTIFY] Staff notified of pending CPD submission from {} (id={})", surveyorName, recordId);
    }

    // ── Private helper ────────────────────────────────────────────────────────

    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            msg.setFrom("noreply@bcls.go.tz");
            mailSender.send(msg);
        } catch (Exception e) {
            log.error("[NOTIFY] Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
