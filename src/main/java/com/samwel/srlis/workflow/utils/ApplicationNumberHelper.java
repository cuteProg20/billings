package com.samwel.srlis.workflow.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class ApplicationNumberHelper {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.BASIC_ISO_DATE; // yyyyMMdd

    // Prevent instantiation
    private ApplicationNumberHelper() {}

    public static String generate() {
        return "APP-" +
                LocalDate.now().format(DATE_FORMAT) +
                "-" +
                Long.toString(System.currentTimeMillis(), 36).toUpperCase();
    }
}

