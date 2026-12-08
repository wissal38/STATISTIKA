package com.ommp.statistika.service;

import com.ommp.statistika.config.ImportConfig;
import com.ommp.statistika.dto.AnomalieImport;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class ImportValidationService {

    private final ImportConfig importConfig;

    public ImportValidationService(ImportConfig importConfig) {
        this.importConfig = importConfig;
    }

    /**
     * Valide une ligne de données selon la configuration
     */
    public List<AnomalieImport> validateLine(int lineNumber, Object[] values) {
        List<AnomalieImport> anomalies = new ArrayList<>();

        if (importConfig.getMapping() == null || importConfig.getMapping().getColumns() == null) {
            return anomalies;
        }

        for (ImportConfig.Column column : importConfig.getMapping().getColumns()) {
            int index = column.getIndex();
            if (index >= values.length) {
                continue;
            }

            Object value = values[index];
            String fieldName = column.getField();

            // Vérifier champ requis
            if (column.isRequired() && isNullOrEmpty(value)) {
                AnomalieImport anomalie = new AnomalieImport();
                anomalie.setNumeroLigne(lineNumber);
                anomalie.setChamp(fieldName);
                anomalie.setMessage("Champ obligatoire manquant");
                anomalies.add(anomalie);
            }

            // Appliquer les règles de validation si une valeur est présente
            if (!isNullOrEmpty(value)) {
                validateField(lineNumber, fieldName, value, anomalies);
            }
        }

        return anomalies;
    }

    /**
     * Applique les règles de validation globales à un champ
     */
    private void validateField(int lineNumber, String fieldName, Object value, List<AnomalieImport> anomalies) {
        if (importConfig.getValidation() == null || importConfig.getValidation().getRules() == null) {
            return;
        }

        for (ImportConfig.Rule rule : importConfig.getValidation().getRules()) {
            if (!rule.getField().equals(fieldName)) {
                continue;
            }

            String stringValue = value.toString().trim();

            // Validation par pattern
            if (rule.getPattern() != null) {
                Pattern pattern = Pattern.compile(rule.getPattern());
                if (!pattern.matcher(stringValue).matches()) {
                    AnomalieImport anomalie = new AnomalieImport();
                    anomalie.setNumeroLigne(lineNumber);
                    anomalie.setChamp(fieldName);
                    anomalie.setMessage(rule.getMessage());
                    anomalies.add(anomalie);
                }
            }

            // Validation par min/max pour les nombres
            if (rule.getMin() != null || rule.getMax() != null) {
                try {
                    long numericValue = Long.parseLong(stringValue);
                    if (rule.getMin() != null && numericValue < rule.getMin()) {
                        AnomalieImport anomalie = new AnomalieImport();
                        anomalie.setNumeroLigne(lineNumber);
                        anomalie.setChamp(fieldName);
                        anomalie.setMessage(rule.getMessage());
                        anomalies.add(anomalie);
                    }
                    if (rule.getMax() != null && numericValue > rule.getMax()) {
                        AnomalieImport anomalie = new AnomalieImport();
                        anomalie.setNumeroLigne(lineNumber);
                        anomalie.setChamp(fieldName);
                        anomalie.setMessage(rule.getMessage());
                        anomalies.add(anomalie);
                    }
                } catch (NumberFormatException e) {
                    // Ignorer si ce n'est pas un nombre
                }
            }
        }
    }

    /**
     * Vérifie si une valeur est null ou vide
     */
    private boolean isNullOrEmpty(Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof String) {
            return ((String) value).trim().isEmpty();
        }
        return false;
    }

    /**
     * Nettoie une valeur selon la configuration (trim, etc.)
     */
    public Object cleanValue(Object value, ImportConfig.Column column) {
        if (value == null) {
            return null;
        }

        if (column.isTrim() && value instanceof String) {
            String trimmed = ((String) value).trim();
            return trimmed.isEmpty() ? null : trimmed;
        }

        return value;
    }
}
