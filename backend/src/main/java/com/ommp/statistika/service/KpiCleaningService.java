package com.ommp.statistika.service;

import com.ommp.statistika.dto.kpi.KpiCleaningResult;
import com.ommp.statistika.dto.kpi.KpiDataset;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class KpiCleaningService {

    // Journal de nettoyage rempli progressivement par chaque étape (champ d'instance
    // afin de respecter les signatures EXACTES imposées par la spécification,
    // qui ne prévoient pas de paramètre cleaningLog sur les méthodes privées).
    private List<String> cleaningLog;

    public KpiCleaningResult clean(KpiDataset dataset) {
        // Réinitialisation du journal pour cette exécution de nettoyage
        this.cleaningLog = new ArrayList<>();

        // Exécution des 4 étapes de nettoyage, dans l'ordre EXACT imposé
        handleMissingValues(dataset);
        int duplicatesRemoved = removeDuplicates(dataset);
        Map<String, Integer> outliersPerColumn = detectOutliers(dataset);
        normalizeFormats(dataset);

        KpiCleaningResult result = new KpiCleaningResult();
        result.setCleanedDataset(dataset);
        result.setCleaningLog(this.cleaningLog);
        result.setDuplicatesRemoved(duplicatesRemoved);
        result.setMissingValuesPerColumn(computeMissingValues(dataset));
        result.setOutliersPerColumn(outliersPerColumn);
        return result;
    }

    /**
     * Gère les valeurs manquantes : imputation par médiane (NUMERIC),
     * par mode (TEXT/BOOLEAN), suppression de ligne si DATE invalide.
     */
    private void handleMissingValues(KpiDataset dataset) {

        Map<String, String> types = dataset.getColumnTypes();
        List<Map<String, Object>> rows = dataset.getRows();

        for (String column : dataset.getColumnNames()) {
            String type = types.getOrDefault(column, "TEXT");
            List<Object> presentValues = rows.stream()
                    .map(row -> row.get(column))
                    .filter(Objects::nonNull)
                    .filter(value -> !String.valueOf(value).trim().isEmpty())
                    .collect(Collectors.toList());

            int missingCount = (int) rows.stream()
                    .map(row -> row.get(column))
                    .filter(value -> value == null || String.valueOf(value).trim().isEmpty())
                    .count();

            if (missingCount == 0) {
                continue;
            }

            switch (type) {
                case "NUMERIC" -> {
                    List<Double> numericValues = presentValues.stream()
                            .map(this::toDoubleSafe)
                            .filter(Objects::nonNull)
                            .sorted()
                            .collect(Collectors.toList());
                    double median = computeMedian(numericValues);
                    rows.forEach(row -> {
                        Object value = row.get(column);
                        if (value == null || String.valueOf(value).trim().isEmpty()) {
                            row.put(column, median);
                        }
                    });
                    cleaningLog.add("Colonne '" + column + "' : " + missingCount + " valeurs manquantes imputées par la médiane (" + median + ")");
                }
                case "TEXT", "BOOLEAN" -> {
                    Map<String, Long> frequency = presentValues.stream()
                            .map(value -> String.valueOf(value).trim().toLowerCase(Locale.ROOT))
                            .filter(s -> !s.isEmpty())
                            .collect(Collectors.groupingBy(s -> s, Collectors.counting()));
                    String mode = frequency.entrySet().stream()
                            .max(Map.Entry.<String, Long>comparingByValue())
                            .map(Map.Entry::getKey)
                            .orElse("");
                    rows.forEach(row -> {
                        Object value = row.get(column);
                        if (value == null || String.valueOf(value).trim().isEmpty()) {
                            row.put(column, mode);
                        }
                    });
                    cleaningLog.add("Colonne '" + column + "' : " + missingCount + " valeurs manquantes imputées par le mode (" + mode + ")");
                }
                case "DATE" -> {
                    Iterator<Map<String, Object>> iterator = rows.iterator();
                    int removed = 0;
                    while (iterator.hasNext()) {
                        Map<String, Object> row = iterator.next();
                        Object value = row.get(column);
                        if (value == null || String.valueOf(value).trim().isEmpty()) {
                            continue;
                        }
                        String valueStr = String.valueOf(value).trim();
                        LocalDate date = parseDateWithMultipleFormats(valueStr);
                        if (date == null) {
                            iterator.remove();
                            removed++;
                        }
                    }
                    cleaningLog.add("Colonne '" + column + "' : " + removed + " lignes supprimées pour date invalide");
                }
                default -> cleaningLog.add("Colonne '" + column + "' : type inconnu, pas d'imputation appliquée");
            }
        }
    }

    /**
     * Détecte et supprime les lignes strictement identiques sur toutes les colonnes.
     * Retourne le nombre de lignes supprimées.
     */
    private int removeDuplicates(KpiDataset dataset) {
        List<Map<String, Object>> rows = dataset.getRows();

        Set<String> uniqueSignatures = new HashSet<>();
        Iterator<Map<String, Object>> iterator = rows.iterator();
        int removed = 0;

        while (iterator.hasNext()) {
            Map<String, Object> row = iterator.next();
            String signature = dataset.getColumnNames().stream()
                    .map(column -> String.valueOf(row.get(column)))
                    .collect(Collectors.joining("|"));
            if (uniqueSignatures.contains(signature)) {
                iterator.remove();
                removed++;
            } else {
                uniqueSignatures.add(signature);
            }
        }

        cleaningLog.add("Suppression de doublons : " + removed + " lignes supprimées");
        return removed;
    }

    /**
     * Détecte les valeurs aberrantes (outliers) pour chaque colonne NUMERIC
     * selon la méthode IQR (Q1 - 1.5*IQR, Q3 + 1.5*IQR).
     */
    private Map<String, Integer> detectOutliers(KpiDataset dataset) {
        Map<String, Integer> outliersPerColumn = new LinkedHashMap<>();

        Map<String, String> types = dataset.getColumnTypes();
        List<Map<String, Object>> rows = dataset.getRows();

        for (String column : dataset.getColumnNames()) {
            if (!"NUMERIC".equals(types.get(column))) {
                outliersPerColumn.put(column, 0);
                continue;
            }

            List<Double> values = rows.stream()
                    .map(row -> toDoubleSafe(row.get(column)))
                    .filter(Objects::nonNull)
                    .sorted()
                    .collect(Collectors.toList());

            if (values.size() < 4) {
                outliersPerColumn.put(column, 0);
                continue;
            }

            double q1 = percentile(values, 25);
            double q3 = percentile(values, 75);
            double iqr = q3 - q1;
            double lower = q1 - 1.5 * iqr;
            double upper = q3 + 1.5 * iqr;

            int count = (int) values.stream()
                    .filter(v -> v < lower || v > upper)
                    .count();
            outliersPerColumn.put(column, count);
            cleaningLog.add("Colonne '" + column + "' : " + count + " valeurs aberrantes détectées");
        }
        return outliersPerColumn;
    }

    /**
     * Normalise les formats : dates au format yyyy-MM-dd, texte trimé et
     * casse uniforme (lowercase sauf première lettre).
     */
    private void normalizeFormats(KpiDataset dataset) {
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        Map<String, String> types = dataset.getColumnTypes();

        dataset.getRows().forEach(row -> {
            for (String column : dataset.getColumnNames()) {
                Object value = row.get(column);
                if (value == null) {
                    continue;
                }
                switch (types.getOrDefault(column, "TEXT")) {
                    case "DATE" -> {
                        try {
                            String dateString = String.valueOf(value).trim();
                            LocalDate date = parseDateWithMultipleFormats(dateString);
                            if (date != null) {
                                row.put(column, outputFormatter.format(date));
                            }
                        } catch (Exception ignored) {
                            // ignore invalid dates qui ont déjà été traitées
                        }
                    }
                    case "TEXT" -> row.put(column, formatText(value));
                    case "BOOLEAN" -> row.put(column, formatText(value));
                    default -> {
                        // aucun format spécial pour NUMERIC
                    }
                }
            }
        });
        cleaningLog.add("Normalisation des formats appliquée : dates en yyyy-MM-dd et texte formaté");
    }

    private Map<String, Integer> computeMissingValues(KpiDataset dataset) {
        Map<String, Integer> missingValues = new LinkedHashMap<>();
        for (String column : dataset.getColumnNames()) {
            int missingCount = (int) dataset.getRows().stream()
                    .map(row -> row.get(column))
                    .filter(value -> value == null || String.valueOf(value).trim().isEmpty())
                    .count();
            missingValues.put(column, missingCount);
        }
        return missingValues;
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

    private double computeMedian(List<Double> values) {
        if (values.isEmpty()) {
            return 0;
        }
        int size = values.size();
        if (size % 2 == 1) {
            return values.get(size / 2);
        }
        return (values.get(size / 2 - 1) + values.get(size / 2)) / 2.0;
    }

    private double percentile(List<Double> values, double percentile) {
        if (values.isEmpty()) {
            return 0;
        }
        double index = percentile / 100.0 * (values.size() - 1);
        int lowerIndex = (int) Math.floor(index);
        int upperIndex = (int) Math.ceil(index);
        if (lowerIndex == upperIndex) {
            return values.get(lowerIndex);
        }
        double lowerValue = values.get(lowerIndex);
        double upperValue = values.get(upperIndex);
        return lowerValue + (upperValue - lowerValue) * (index - lowerIndex);
    }

    private String formatText(Object value) {
        String text = String.valueOf(value).trim().toLowerCase(Locale.ROOT);
        if (text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1);
    }

    private LocalDate parseDateWithMultipleFormats(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }
        
        String[] formats = {
            "dd/MM/yyyy", "dd-MM-yyyy", "dd.MM.yyyy",
            "yyyy-MM-dd", "yyyy/MM/dd", "yyyy.MM.dd",
            "dd/MM/yy", "dd-MM-yy", "dd.MM.yy"
        };
        
        for (String format : formats) {
            try {
                DateTimeFormatter formatter = 
                    DateTimeFormatter.ofPattern(format)
                        .withResolverStyle(java.time.format.ResolverStyle.STRICT);
                return LocalDate.parse(dateString.trim(), formatter);
            } catch (Exception ignored) {
                // Try next format
            }
        }
        
        // Try ISO format as fallback with STRICT resolver style
        try {
            DateTimeFormatter isoFormatter = 
                DateTimeFormatter.ISO_LOCAL_DATE
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);
            return LocalDate.parse(dateString.trim(), isoFormatter);
        } catch (Exception ignored) {
            return null;
        }
    }
}
