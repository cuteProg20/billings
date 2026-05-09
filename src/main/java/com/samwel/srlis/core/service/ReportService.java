package com.samwel.srlis.core.service;

import com.samwel.srlis.metadata.utils.ReportUtil;
import org.springframework.core.io.ResourceLoader;
import java.util.List;
import java.util.Map;

public interface ReportService {

    /**
     * Generic method to generate reports for any entity type
     */
    <T> byte[] generateReport(
            List<T> data,
            String jasperResourcePath,
            Map<String, Object> parameters,
            ReportUtil.ReportFormat format,
            ResourceLoader resourceLoader
    ) throws Exception;

    /**
     * Generate report with default parameters
     */
    <T> byte[] generateReport(
            List<T> data,
            String jasperResourcePath,
            ReportUtil.ReportFormat format,
            ResourceLoader resourceLoader
    ) throws Exception;
}