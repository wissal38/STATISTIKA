package com.ommp.statistika.service;

import com.ommp.statistika.dto.kpi.KpiCleaningResult;
import com.ommp.statistika.dto.kpi.KpiDataset;
import com.ommp.statistika.dto.kpi.KpiReport;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class KpiCalculationService {

    public KpiReport calculate(KpiCleaningResult cleaningResult) {
        KpiDataset dataset = cleaningResult.getCleanedDataset();
        int totalRows = dataset.getRows().size() + cleaningResult.getDuplicatesRemoved();
        int rowsAfterCleaning = dataset.getRows().size();
        int duplicatesRemoved = cleaningResult.getDuplicatesRemoved();

        Map<String, KpiReport.ColumnMetrics> columns = new LinkedHashMap<>();

        for (String column : dataset.getColumnNames()) {
            String type = dataset.getColumnTypes().getOrDefault(column, "TEXT");
            KpiReport.ColumnMetrics columnMetrics = new KpiReport.ColumnMetrics();
            columnMetrics.setType(type.toLowerCase());
            
            // DEBUG LOG: Print type used in response building
            System.out.println("DEBUG KpiCalculationService.calculate: Column '" + column + 
                "' - type from dataset.getColumnTypes() = '" + type + 
                "' -> type in response = '" + type.toLowerCase() + "'");

            if ("NUMERIC".equals(type)) {
                List<Double> numericValues = dataset.getRows().stream()
                        .map(row -> toDoubleSafe(row.get(column)))
                        .filter(Objects::nonNull)
                        .sorted()
                        .collect(Collectors.toList());

                double min = numericValues.isEmpty() ? 0 : numericValues.get(0);
                double max = numericValues.isEmpty() ? 0 : numericValues.get(numericValues.size() - 1);
                double mean = numericValues.isEmpty() ? 0 : numericValues.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                double median = numericValues.isEmpty() ? 0 : computeMedian(numericValues);
                double missingPercent = computeMissingPercent(dataset, column);
                double outliersPercent = computeOutliersPercent(dataset, column, numericValues);

                columnMetrics.setMin(min);
                columnMetrics.setMax(max);
                columnMetrics.setMean(mean);
                columnMetrics.setMedian(median);
                columnMetrics.setMissingPercent(missingPercent);
                columnMetrics.setOutliersPercent(outliersPercent);
            } else {
                columnMetrics.setMissingPercent(computeMissingPercent(dataset, column));
                columnMetrics.setOutliersPercent(0);
            }

            columns.put(column, columnMetrics);
        }

        KpiReport.GlobalMetrics global = new KpiReport.GlobalMetrics();
        global.setTotalRows(totalRows);
        global.setRowsAfterCleaning(rowsAfterCleaning);
        global.setDuplicatesRemoved(duplicatesRemoved);
        global.setTotalMissingValues(computeTotalMissingValues(dataset));
        global.setCompletenessRate(computeCompletenessRate(dataset));
        global.setQualityScore(computeQualityScore(computeCompletenessRate(dataset), duplicatesRemoved, dataset));

        KpiReport report = new KpiReport();
        report.setGlobal(global);
        report.setColumns(columns);
        return report;
    }

    private int computeTotalMissingValues(KpiDataset dataset) {
        int totalMissing = (int) dataset.getRows().stream()
                .flatMap(row -> dataset.getColumnNames().stream().map(column -> row.get(column)))
                .filter(value -> value == null || String.valueOf(value).trim().isEmpty())
                .count();
        return totalMissing;
    }

    private double computeCompletenessRate(KpiDataset dataset) {
        int totalCells = dataset.getColumnNames().size() * dataset.getRows().size();
        if (totalCells == 0) {
            return 0;
        }
        int nonEmptyCells = (int) dataset.getRows().stream()
                .flatMap(row -> dataset.getColumnNames().stream().map(column -> row.get(column)))
                .filter(Objects::nonNull)
                .filter(value -> !String.valueOf(value).trim().isEmpty())
                .count();
        return round(100.0 * nonEmptyCells / totalCells);
    }

    private double computeQualityScore(double completenessRate, int duplicatesRemoved, KpiDataset dataset) {
        int totalRows = dataset.getRows().size() + duplicatesRemoved;
        double uniqueness = totalRows == 0 ? 100 : round(100.0 * (totalRows - duplicatesRemoved) / totalRows);
        // Coherence is based on data type consistency and format validity
        // For now, use completeness rate as a proxy for coherence
        double coherence = completenessRate * 0.95; // Slightly reduced to account for potential format issues
        double weighted = completenessRate * 0.5 + coherence * 0.3 + uniqueness * 0.2;
        return round(weighted);
    }

    private double computeMissingPercent(KpiDataset dataset, String column) {
        int totalRows = dataset.getRows().size();
        if (totalRows == 0) {
            return 0;
        }
        int missing = (int) dataset.getRows().stream()
                .map(row -> row.get(column))
                .filter(value -> value == null || String.valueOf(value).trim().isEmpty())
                .count();
        return round(100.0 * missing / totalRows);
    }

    private double computeOutliersPercent(KpiDataset dataset, String column, List<Double> values) {
        int totalRows = dataset.getRows().size();
        if (totalRows == 0 || values.size() < 4) {
            return 0;
        }
        double q1 = percentile(values, 25);
        double q3 = percentile(values, 75);
        double iqr = q3 - q1;
        double lower = q1 - 1.5 * iqr;
        double upper = q3 + 1.5 * iqr;
        long outlierCount = values.stream().filter(v -> v < lower || v > upper).count();
        return round(100.0 * outlierCount / totalRows);
    }

    private double computeMedian(List<Double> values) {
        int size = values.size();
        if (size % 2 == 1) {
            return values.get(size / 2);
        }
        return (values.get(size / 2 - 1) + values.get(size / 2)) / 2.0;
    }

    private Double toDoubleSafe(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Double.parseDouble(String.valueOf(value).replace(',', '.').trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private double percentile(List<Double> values, double percentile) {
        if (values.isEmpty()) {
            return 0;
        }
        double index = percentile / 100.0 * (values.size() - 1);
        int lower = (int) Math.floor(index);
        int upper = (int) Math.ceil(index);
        if (lower == upper) {
            return values.get(lower);
        }
        return values.get(lower) + (values.get(upper) - values.get(lower)) * (index - lower);
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
