package com.ommp.statistika.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;
import org.apache.poi.ss.usermodel.DateUtil;

/**
 * Utility class for data cleaning and normalization
 * Handles trimming, date formatting, numeric parsing, and validation
 */
public class DataCleaner {

    private static final DateTimeFormatter[] DATE_FORMATTERS = {
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("dd-MM-yy"),
        DateTimeFormatter.ofPattern("dd/MM/yy"),
        DateTimeFormatter.ISO_LOCAL_DATE,
        DateTimeFormatter.ISO_LOCAL_DATE_TIME
    };

    private static final DateTimeFormatter[] DATETIME_FORMATTERS = {
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("dd-MM-yy HH:mm:ss")
    };

    private static final Pattern NUMERIC_PATTERN = Pattern.compile("-?\\d+([,.]\\d+)?");

    /**
     * Clean and trim text field
     */
    public static String cleanText(Object value) {
        if (value == null) {
            return null;
        }
        String text = value.toString().trim();
        return text.isEmpty() ? null : text;
    }

    /**
     * Normalize text to uppercase and trim
     */
    public static String normalizeText(Object value) {
        String cleaned = cleanText(value);
        return cleaned == null ? null : cleaned.toUpperCase();
    }

    /**
     * Parse date with multiple format support
     */
    public static LocalDate parseDate(Object value) throws DateTimeParseException {
        if (value == null) {
            return null;
        }

        if (value instanceof LocalDate) {
            return (LocalDate) value;
        }

        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).toLocalDate();
        }

        if (value instanceof Number) {
            double excelDate = ((Number) value).doubleValue();
            if (DateUtil.isValidExcelDate(excelDate)) {
                return DateUtil.getJavaDate(excelDate).toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
            }
        }

        String dateStr = value.toString().trim();
        if (dateStr.isEmpty()) {
            return null;
        }

        // Try all supported date formats
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(dateStr, formatter);
            } catch (DateTimeParseException e) {
                // Continue to next format
            }
        }

        // Try parsing as LocalDateTime and extract date
        for (DateTimeFormatter formatter : DATETIME_FORMATTERS) {
            try {
                return LocalDateTime.parse(dateStr, formatter).toLocalDate();
            } catch (DateTimeParseException e) {
                // Continue to next format
            }
        }

        // If all else fails, throw exception with helpful message
        throw new DateTimeParseException("Unable to parse date: " + dateStr, dateStr, 0);
    }

    /**
     * Parse datetime with multiple format support
     */
    public static LocalDateTime parseDateTime(Object value) throws DateTimeParseException {
        if (value == null) {
            return null;
        }

        if (value instanceof LocalDateTime) {
            return (LocalDateTime) value;
        }

        if (value instanceof LocalDate) {
            return ((LocalDate) value).atStartOfDay();
        }

        if (value instanceof Number) {
            double excelDate = ((Number) value).doubleValue();
            if (DateUtil.isValidExcelDate(excelDate)) {
                return DateUtil.getJavaDate(excelDate).toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
            }
        }

        String dateTimeStr = value.toString().trim();
        if (dateTimeStr.isEmpty()) {
            return null;
        }

        // Try all supported datetime formats
        for (DateTimeFormatter formatter : DATETIME_FORMATTERS) {
            try {
                return LocalDateTime.parse(dateTimeStr, formatter);
            } catch (DateTimeParseException e) {
                // Continue to next format
            }
        }

        // Try parsing as date and converting to datetime
        LocalDate date = parseDate(value);
        return date == null ? null : date.atStartOfDay();
    }

    /**
     * Parse numeric value, handling various separators and formats
     */
    public static Double parseDouble(Object value) throws NumberFormatException {
        if (value == null || (value instanceof String && ((String) value).trim().isEmpty())) {
            return null;
        }

        String numStr = value.toString().trim();

        // Replace comma with dot for decimal parsing
        numStr = numStr.replace(",", ".");

        if (!NUMERIC_PATTERN.matcher(numStr).matches()) {
            throw new NumberFormatException("Invalid numeric value: " + numStr);
        }

        return Double.parseDouble(numStr);
    }

    /**
     * Parse numeric value as Long
     */
    public static Long parseLong(Object value) throws NumberFormatException {
        if (value == null || (value instanceof String && ((String) value).trim().isEmpty())) {
            return null;
        }

        String numStr = value.toString().trim();
        // Remove decimal part if exists
        if (numStr.contains(".") || numStr.contains(",")) {
            numStr = numStr.substring(0, numStr.indexOf(numStr.contains(".") ? '.' : ','));
        }

        return Long.parseLong(numStr.trim());
    }

    /**
     * Parse boolean value
     */
    public static Boolean parseBoolean(Object value) {
        if (value == null) {
            return null;
        }

        String boolStr = value.toString().trim().toUpperCase();
        return boolStr.matches("^(OUI|YES|TRUE|1|Y)$");
    }

    /**
     * Validate date is not in future
     */
    public static boolean isDateInFuture(LocalDate date) {
        return date != null && date.isAfter(LocalDate.now());
    }

    /**
     * Validate date is not too far in past (more than 50 years)
     */
    public static boolean isDateTooOld(LocalDate date) {
        return date != null && date.isBefore(LocalDate.now().minusYears(50));
    }

    /**
     * Validate quantity is positive
     */
    public static boolean isValidQuantity(Number quantity) {
        return quantity != null && quantity.doubleValue() >= 0;
    }

    /**
     * Validate value is within range
     */
    public static boolean isInRange(Double value, Double min, Double max) {
        if (value == null) return true;
        return (min == null || value >= min) && (max == null || value <= max);
    }

    /**
     * Generate validation error message
     */
    public static String getValidationError(String fieldName, String value, String reason) {
        return String.format("Champ '%s': %s (valeur: '%s')", fieldName, reason, value);
    }

    private static String getStringValue(Map<String, Object> rowData, String... keys) {
        for (String key : keys) {
            if (key == null) {
                continue;
            }
            Object value = rowData.get(key);
            if (value == null) {
                continue;
            }
            String text = value.toString().trim();
            if (!text.isEmpty()) {
                return text;
            }
        }
        return "";
    }

    private static String normalizeDateKeyValue(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof java.time.LocalDate) {
            return ((java.time.LocalDate) value).toString();
        }
        if (value instanceof java.time.LocalDateTime) {
            return ((java.time.LocalDateTime) value).toLocalDate().toString();
        }
        try {
            java.time.LocalDate date = parseDate(value);
            if (date != null) {
                return date.toString();
            }
        } catch (Exception ignored) {
            // fallback to raw string
        }
        return value.toString().trim();
    }

    /**
     * Build duplicate detection key from available import values.
     */
    public static String generateRowKey(Map<String, Object> rowData) {
        String prCode = getStringValue(rowData, "PR_CODE");
        String prAn = getStringValue(rowData, "PR_AN");
        String portNum = getStringValue(rowData, "PORT_NUM");
        String ddArrRade = getStringValue(rowData, "DD_ARR_RADE");

        boolean hasPrimaryKey = !(prCode.isEmpty() && prAn.isEmpty() && portNum.isEmpty() && ddArrRade.isEmpty());

        if (!hasPrimaryKey) {
            System.out.println("[DUPLICATE_CHECK] WARNING: primary duplicate key fields are empty. Falling back to raw import columns.");

            String fallbackPort = getStringValue(rowData, "PORT_NUM", "PORT", "Port");
            String fallbackDate = normalizeDateKeyValue(rowData.getOrDefault("DD_ARR_RADE", rowData.get("Date_Escale")));
            if (fallbackDate.isEmpty()) {
                fallbackDate = normalizeDateKeyValue(rowData.get("DATE_ESCALE"));
            }
            String fallbackShip = getStringValue(rowData, "NOM_NAVIRE", "Nom_Navire", "NAVIRE");

            if (fallbackPort.isEmpty() && fallbackDate.isEmpty() && fallbackShip.isEmpty()) {
                System.out.println("[DUPLICATE_CHECK] Skipping duplicate detection because no usable fallback key values are present.");
                return null;
            }

            StringBuilder key = new StringBuilder();
            key.append(fallbackPort).append("|");
            key.append(fallbackDate).append("|");
            key.append(fallbackShip);
            String generatedKey = key.toString();
            System.out.println("[DUPLICATE_CHECK] Fallback values - PORT: " + fallbackPort + ", DATE_ESCALE: " + fallbackDate + ", NAVIRE: " + fallbackShip);
            System.out.println("[DUPLICATE_CHECK] Generated fallback key: " + generatedKey);
            return generatedKey;
        }

        StringBuilder key = new StringBuilder();
        key.append(prCode).append("|");
        key.append(prAn).append("|");
        key.append(portNum).append("|");
        key.append(ddArrRade);

        String generatedKey = key.toString();
        System.out.println("[DUPLICATE_CHECK] Raw values - PR_CODE: " + prCode + ", PR_AN: " + prAn + ", PORT_NUM: " + portNum + ", DD_ARR_RADE: " + ddArrRade);
        System.out.println("[DUPLICATE_CHECK] Generated key: " + generatedKey);

        if (prCode.isEmpty() || prAn.isEmpty() || portNum.isEmpty() || ddArrRade.isEmpty()) {
            System.out.println("[DUPLICATE_CHECK] WARNING: one or more primary duplicate key fields are empty.");
        }

        return generatedKey;
    }
}
