package com.ommp.statistika.service;

import com.ommp.statistika.dto.kpi.KpiDataset;
import com.ommp.statistika.exception.KpiProcessingException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class KpiFileReaderService {

    public KpiDataset readFile(MultipartFile file) throws KpiProcessingException {
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.toLowerCase().endsWith(".csv") && !filename.toLowerCase().endsWith(".xlsx") && !filename.toLowerCase().endsWith(".xls"))) {
            throw new KpiProcessingException("Format non supporté");
        }

        try (InputStream inputStream = new BufferedInputStream(file.getInputStream())) {
            if (filename.toLowerCase().endsWith(".csv")) {
                return readCsv(inputStream);
            }
            return readExcel(inputStream);
        } catch (IOException e) {
            throw new KpiProcessingException("Erreur pendant la lecture du fichier : " + e.getMessage(), e);
        }
    }

    private KpiDataset readCsv(InputStream inputStream) throws KpiProcessingException {
        try {
            byte[] sample = inputStream.readNBytes(1024);
            String sampleText = new String(sample, Charset.forName("UTF-8"));
            String separator = detectSeparator(sampleText);
            Charset encoding = detectEncoding(sample);

            String content = new String(sample, encoding) + new String(inputStream.readAllBytes(), encoding);
            List<String> lines = Arrays.stream(content.split("\r?\n"))
                    .filter(line -> !line.trim().isEmpty())
                    .collect(Collectors.toList());

            if (lines.isEmpty()) {
                throw new KpiProcessingException("Fichier vide");
            }

            List<String> headers = parseCsvLine(lines.get(0), separator);
            if (headers.isEmpty()) {
                throw new KpiProcessingException("Fichier vide");
            }

            List<Map<String, Object>> rows = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                List<String> values = parseCsvLine(lines.get(i), separator);
                if (values.stream().allMatch(String::isEmpty)) {
                    continue;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    String header = headers.get(j);
                    String cellValue = j < values.size() ? values.get(j) : "";
                    row.put(header, cellValue);
                }
                rows.add(row);
            }

            if (rows.isEmpty()) {
                throw new KpiProcessingException("Fichier vide");
            }

            KpiDataset dataset = new KpiDataset();
            dataset.setColumnNames(headers);
            dataset.setRows(rows);
            dataset.setColumnTypes(detectColumnTypes(headers, rows));
            return dataset;
        } catch (IOException e) {
            throw new KpiProcessingException("Encodage invalide ou lecture CSV impossible", e);
        }
    }

    private KpiDataset readExcel(InputStream inputStream) throws IOException, KpiProcessingException {
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
                throw new KpiProcessingException("Fichier vide");
            }

            Iterator<Row> rowIterator = sheet.iterator();
            if (!rowIterator.hasNext()) {
                throw new KpiProcessingException("Fichier vide");
            }

            Row headerRow = rowIterator.next();
            List<String> headers = new ArrayList<>();
            headerRow.forEach(cell -> headers.add(getCellStringValue(cell)));

            if (headers.isEmpty()) {
                throw new KpiProcessingException("Fichier vide");
            }

            List<Map<String, Object>> rows = new ArrayList<>();
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                Map<String, Object> rowMap = new LinkedHashMap<>();
                for (int i = 0; i < headers.size(); i++) {
                    Cell cell = row.getCell(i);
                    rowMap.put(headers.get(i), getCellValue(cell));
                }
                if (rowMap.values().stream().allMatch(Objects::isNull)) {
                    continue;
                }
                rows.add(rowMap);
            }

            if (rows.isEmpty()) {
                throw new KpiProcessingException("Fichier vide");
            }

            KpiDataset dataset = new KpiDataset();
            dataset.setColumnNames(headers);
            dataset.setRows(rows);
            dataset.setColumnTypes(detectColumnTypes(headers, rows));
            return dataset;
        }
    }

    private String detectSeparator(String sampleText) {
        long commaCount = sampleText.chars().filter(ch -> ch == ',').count();
        long semicolonCount = sampleText.chars().filter(ch -> ch == ';').count();
        return semicolonCount > commaCount ? ";" : ",";
    }

    private Charset detectEncoding(byte[] sample) {
        String text = new String(sample, Charset.forName("UTF-8"));
        if (text.contains("�")) {
            return Charset.forName("ISO-8859-1");
        }
        return Charset.forName("UTF-8");
    }

    private List<String> parseCsvLine(String line, String separator) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
                continue;
            }
            if (c == separator.charAt(0) && !inQuotes) {
                values.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        values.add(current.toString().trim());
        return values;
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    private Object getCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue().toLocalDate();
                }
                yield cell.getNumericCellValue();
            }
            case BOOLEAN -> cell.getBooleanCellValue();
            case FORMULA -> cell.getCellFormula();
            default -> null;
        };
    }

    private Map<String, String> detectColumnTypes(List<String> headers, List<Map<String, Object>> rows) {
        Map<String, String> columnTypes = new LinkedHashMap<>();
        for (String header : headers) {
            columnTypes.put(header, "TEXT");
        }

        for (String header : headers) {
            int numericCount = 0;
            int dateCount = 0;
            int boolCount = 0;
            int totalCount = 0;

            for (Map<String, Object> row : rows) {
                Object cell = row.get(header);
                if (cell == null) {
                    continue;
                }
                if (cell instanceof Number) {
                    numericCount++;
                    totalCount++;
                } else if (cell instanceof Boolean) {
                    boolCount++;
                    totalCount++;
                } else if (cell instanceof java.time.LocalDate) {
                    dateCount++;
                    totalCount++;
                } else {
                    String value = String.valueOf(cell).trim();
                    if (value.isEmpty()) {
                        continue;
                    }
                    totalCount++;
                    if (isNumeric(value)) {
                        numericCount++;
                    }
                    if (isBoolean(value)) {
                        boolCount++;
                    }
                    if (isDate(value)) {
                        dateCount++;
                    }
                }
            }

            // Classify by majority (≥95% threshold)
            if (totalCount == 0) {
                columnTypes.put(header, "TEXT");
            } else {
                double numericRatio = (double) numericCount / totalCount;
                double dateRatio = (double) dateCount / totalCount;
                double boolRatio = (double) boolCount / totalCount;

                String detectedType;
                if (dateRatio >= 0.95) {
                    detectedType = "DATE";
                } else if (numericRatio >= 0.95) {
                    detectedType = "NUMERIC";
                } else if (boolRatio >= 0.95) {
                    detectedType = "BOOLEAN";
                } else {
                    detectedType = "TEXT";
                }
                columnTypes.put(header, detectedType);
                
                // DEBUG LOG: Print column type detection
                System.out.println("DEBUG KpiFileReaderService.detectColumnTypes: Column '" + header + 
                    "' - totalCount=" + totalCount + ", dateRatio=" + dateRatio + 
                    ", numericRatio=" + numericRatio + ", boolRatio=" + boolRatio + 
                    " -> DETECTED TYPE: " + detectedType);
            }
        }
        return columnTypes;
    }

    private boolean isNumeric(String value) {
        try {
            Double.parseDouble(value.replace(',', '.'));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isBoolean(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        return "true".equals(normalized) || "false".equals(normalized) || "oui".equals(normalized) || "non".equals(normalized);
    }

    private boolean isDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        
        // Try multiple date formats with STRICT resolver style
        String[] formats = {
            "dd/MM/yyyy", "dd-MM-yyyy", "dd.MM.yyyy",
            "yyyy-MM-dd", "yyyy/MM/dd", "yyyy.MM.dd",
            "dd/MM/yy", "dd-MM-yy", "dd.MM.yy"
        };
        
        for (String format : formats) {
            try {
                java.time.format.DateTimeFormatter formatter = 
                    java.time.format.DateTimeFormatter.ofPattern(format)
                        .withResolverStyle(java.time.format.ResolverStyle.STRICT);
                java.time.LocalDate.parse(value.trim(), formatter);
                return true;  // Valid date (strict validation rejects invalid calendar dates like 31/02/2026)
            } catch (Exception ignored) {
                // Try next format
            }
        }
        
        // Try ISO format as fallback with STRICT resolver style
        try {
            java.time.format.DateTimeFormatter isoFormatter = 
                java.time.format.DateTimeFormatter.ISO_LOCAL_DATE
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);
            java.time.LocalDate.parse(value.trim(), isoFormatter);
            return true;
        } catch (Exception ignored) {
            return false;  // Not a date at all
        }
    }
}
