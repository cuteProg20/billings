package com.samwel.srlis.core.utils;

import lombok.Getter;

@Getter
public enum ReportType {
    REGION("regions_summary_all", "classpath:reports/region.jasper"),
    LICENSE("licenses", "classpath:reports/license.jasper"),
    CERTIFICATE("certificates", "classpath:reports/certificate.jasper");

    private final String defaultBaseFilename;
    private final String jasperTemplatePath;

    ReportType(String defaultBaseFilename, String jasperTemplatePath) {
        this.defaultBaseFilename = defaultBaseFilename;
        this.jasperTemplatePath = jasperTemplatePath;
    }
}
