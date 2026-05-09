package com.samwel.srlis.compliance.service;

import java.util.UUID;

/**
 * CM-07: CPD reminder notifications and compliance alerts.
 * TC-CM07-01: reminders at 90, 30, 7 days before deadline.
 * TC-CM07-02: compliant surveyors receive no reminders.
 */
public interface NotificationService {

    /**
     * Send a CPD deadline reminder to a non-compliant surveyor.
     *
     * @param surveyorId     target surveyor
     * @param daysRemaining  90, 30 or 7
     * @param pointsShort    how many points still needed
     */
    void sendCPDReminder(Long surveyorId, long daysRemaining, int pointsShort);

    /**
     * Bulk send: loops through all non-compliant surveyors and fires reminders.
     * Called by the scheduler at each reminder window.
     */
    void sendBulkCPDReminders(long daysRemaining, int year);

    /**
     * Notify the surveyor that their license has been suspended due to a
     * disciplinary outcome (TC-CM08-01).
     */
    void sendSuspensionNotice(Long surveyorId, String caseNumber, String decisionType);

    /**
     * Notify staff about a new pending CPD submission awaiting review.
     */
    void notifyStaffPendingCPD(Long recordId, String surveyorName);
}
