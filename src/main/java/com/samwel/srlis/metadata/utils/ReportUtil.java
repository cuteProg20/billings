package com.samwel.srlis.metadata.utils;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleWriterExporterOutput;
import net.sf.jasperreports.export.SimpleCsvExporterConfiguration;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportUtil {

    private static final Logger log = LoggerFactory.getLogger(ReportUtil.class);

    /**
     * Enum for supported report formats
     */
    public enum ReportFormat {
        PDF, EXCEL, CSV
    }

    /**
     * Generates a report in the specified format (PDF, EXCEL, CSV).
     *
     * @param data The list of beans for the report data source.
     * @param jasperStream The InputStream pointing to the compiled .jasper file resource.
     * @param parameters Custom report parameters.
     * @param format The desired output format (PDF, EXCEL, or CSV).
     * @return The report content as a byte array.
     */
    public static <T> byte[] generateReport(
            List<T> data,
            InputStream jasperStream,
            Map<String, Object> parameters,
            ReportFormat format
    ) throws JRException, IOException {

        log.info("Generating report in {} format for {} records", format, data.size());

        // 1. Load compiled JasperReport and fill the report
        JasperReport jasperReport = (JasperReport) JRLoader.loadObject(jasperStream);
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);

        if (parameters == null) {
            parameters = new HashMap<>();
        }

        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

        // 2. Export based on format
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {

            switch (format) {
                case PDF:
                    log.debug("Exporting to PDF format");
                    JasperExportManager.exportReportToPdfStream(jasperPrint, byteArrayOutputStream);
                    break;

                case EXCEL:
                    log.debug("Exporting to Excel format");
                    JRXlsxExporter xlsxExporter = new JRXlsxExporter();
                    xlsxExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    xlsxExporter.setExporterOutput(new SimpleOutputStreamExporterOutput(byteArrayOutputStream));

                    SimpleXlsxReportConfiguration xlsxConfig = new SimpleXlsxReportConfiguration();
                    xlsxConfig.setOnePagePerSheet(false);
                    xlsxConfig.setRemoveEmptySpaceBetweenRows(true);
                    xlsxConfig.setDetectCellType(true);
                    xlsxConfig.setCollapseRowSpan(false);
                    xlsxExporter.setConfiguration(xlsxConfig);

                    xlsxExporter.exportReport();
                    break;

                case CSV:
                    log.debug("Exporting to CSV format");
                    JRCsvExporter csvExporter = new JRCsvExporter();
                    csvExporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                    csvExporter.setExporterOutput(new SimpleWriterExporterOutput(byteArrayOutputStream));

                    SimpleCsvExporterConfiguration csvConfig = new SimpleCsvExporterConfiguration();
                    csvConfig.setFieldDelimiter(",");
                    csvConfig.setRecordDelimiter("\r\n");
                    csvExporter.setConfiguration(csvConfig);

                    csvExporter.exportReport();
                    break;

                default:
                    throw new IllegalArgumentException("Unsupported report format: " + format);
            }

            log.info("Report generated successfully. Size: {} bytes", byteArrayOutputStream.size());
            return byteArrayOutputStream.toByteArray();

        } catch (JRException e) {
            log.error("JasperReports exception during report generation: {}", e.getMessage(), e);
            throw e;
        } catch (IOException e) {
            log.error("IO exception during report generation: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Overloaded method with default parameters
     */
    public static <T> byte[] generateReport(
            List<T> data,
            InputStream jasperStream,
            ReportFormat format
    ) throws JRException, IOException {
        return generateReport(data, jasperStream, new HashMap<>(), format);
    }
}