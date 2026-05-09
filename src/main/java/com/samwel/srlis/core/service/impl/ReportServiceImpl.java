package com.samwel.srlis.core.service.impl;

import com.samwel.srlis.core.service.ReportService;
import com.samwel.srlis.metadata.utils.ReportUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportServiceImpl implements ReportService {

    @Override
    public <T> byte[] generateReport(
            List<T> data,
            String jasperResourcePath,
            Map<String, Object> parameters,
            ReportUtil.ReportFormat format,
            ResourceLoader resourceLoader
    ) throws Exception {

        log.info("Generating report from {} for {} records", jasperResourcePath, data.size());

        try (InputStream jasperStream = resourceLoader.getResource(jasperResourcePath).getInputStream()) {
            return ReportUtil.generateReport(data, jasperStream, parameters, format);
        }
    }

    @Override
    public <T> byte[] generateReport(
            List<T> data,
            String jasperResourcePath,
            ReportUtil.ReportFormat format,
            ResourceLoader resourceLoader
    ) throws Exception {
        return generateReport(data, jasperResourcePath, new HashMap<>(), format, resourceLoader);
    }
}