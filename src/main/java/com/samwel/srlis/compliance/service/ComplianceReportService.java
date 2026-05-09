package com.samwel.srlis.compliance.service;

import com.samwel.srlis.compliance.dto.ComplianceSummaryDto;

public interface ComplianceReportService {

    /** CM-06: Aggregated quarterly board report (TC-CM06-01). */
    ComplianceSummaryDto getQuarterlyReport(int quarter, int year);

    /** CM-06: Export report as PDF bytes (TC-CM06-02). */
    byte[] exportPdf(int quarter, int year);
}
