package com.ommp.statistika.config;

import lombok.Getter;
import java.util.*;

/**
 * Manages column mapping for flexible Excel/CSV import
 * Maps column names to entity field names, supporting variations and aliases
 */
@Getter
public class ColumnMapping {

    private final Map<String, String> columnAliases = new HashMap<>();
    private final Set<String> requiredColumns = new HashSet<>();
    private final Set<String> optionalColumns = new HashSet<>();
    private final Map<String, Integer> detectedColumns = new HashMap<>();
    
    public ColumnMapping() {
        initializeColumnAliases();
        initializeRequiredColumns();
        initializeOptionalColumns();
    }

    private void initializeColumnAliases() {
        // Primary key and identifiers
        columnAliases.put("pr_code", "PR_CODE");
        columnAliases.put("pr_an", "PR_AN");
        columnAliases.put("port_num", "PORT_NUM");
        columnAliases.put("port_number", "PORT_NUM");
        columnAliases.put("num_passeport", "NUM_PASSEPORT");
        columnAliases.put("num_passe", "NUM_PASSEPORT");
        
        // Dates
        columnAliases.put("dd_arr_rade", "DD_ARR_RADE");
        columnAliases.put("date_arrivee", "DD_ARR_RADE");
        columnAliases.put("date_escale", "DD_ARR_RADE");
        columnAliases.put("dateescale", "DD_ARR_RADE");
        columnAliases.put("ddhh_entree", "DDHH_ENTREE");
        columnAliases.put("date_entree", "DDHH_ENTREE");
        columnAliases.put("ddhh_sortie", "DDHH_SORTIE");
        columnAliases.put("date_sortie", "DDHH_SORTIE");
        columnAliases.put("ddhh_etd", "DDHH_ETD");
        
        // Ship/Vessel info
        columnAliases.put("navire", "NAVIRE");
        columnAliases.put("nom_capitaine", "NOM_CAPITAINE");
        columnAliases.put("captain_name", "NOM_CAPITAINE");
        
        // Port info
        columnAliases.put("port", "PORT_NUM");
        columnAliases.put("typesc_code", "TYPESC_CODE");
        columnAliases.put("type_escale", "TYPESC_CODE");
        columnAliases.put("poste_code", "POSTE_CODE");
        columnAliases.put("poste_quai_code", "POSTE_QUAI_CODE");
        columnAliases.put("port_provenance", "PORT_NUM_PROVENANCE");
        columnAliases.put("port_lointain", "PORT_NUM_PORT_LOINTAIN");
        
        // Measurements
        columnAliases.put("long_arrivee", "LONG_ARRIVEE");
        columnAliases.put("larg_arrivee", "LARG_ARRIVEE");
        columnAliases.put("t_air_max", "T_AIR_MAX");
        columnAliases.put("t_eau_arrivee", "T_EAU_ARRIVEE");
        columnAliases.put("t_eau_sortie", "T_EAU_SORTIE");
        
        // Cargo info
        columnAliases.put("cabs", "CABS");
        columnAliases.put("cabe", "CABE");
        columnAliases.put("tgr", "TGR");
        columnAliases.put("cport", "CPORT");
        
        // Other
        columnAliases.put("mgnue", "MGNUE");
        columnAliases.put("mgnus", "MGNUS");
        columnAliases.put("num_passe", "NUM_PASSE");
        columnAliases.put("nom_navire", "NAVIRE");
    }

    private void initializeRequiredColumns() {
        // Import is intentionally permissive: no required column set is enforced.
    }

    private void initializeOptionalColumns() {
        // Import is intentionally permissive: optional column presence is not enforced.
    }

    /**
     * Detect columns from header row, matching by name and aliases
     */
    public void detectColumns(List<String> headerRow) {
        detectedColumns.clear();
        
        System.out.println("[COLUMN_MAPPING] Raw headers from file: " + headerRow);
        
        for (int i = 0; i < headerRow.size(); i++) {
            String header = headerRow.get(i).trim().toUpperCase();
            String standardName = normalizeColumnName(header);
            
            System.out.println("[COLUMN_MAPPING] Processing header " + i + ": '" + headerRow.get(i) + "' -> normalized: '" + standardName + "'");
            
            if (columnAliases.containsKey(standardName)) {
                String fieldName = columnAliases.get(standardName);
                detectedColumns.put(fieldName, i);
                System.out.println("[COLUMN_MAPPING] Mapped to field: " + fieldName + " (column index: " + i + ")");
            } else {
                System.out.println("[COLUMN_MAPPING] No mapping found for: " + standardName);
            }
        }
        
        // Log specific fields used for duplicate detection
        System.out.println("[COLUMN_MAPPING] Duplicate detection field mappings:");
        System.out.println("[COLUMN_MAPPING]   PR_CODE -> " + detectedColumns.get("PR_CODE"));
        System.out.println("[COLUMN_MAPPING]   PR_AN -> " + detectedColumns.get("PR_AN"));
        System.out.println("[COLUMN_MAPPING]   PORT_NUM -> " + detectedColumns.get("PORT_NUM"));
        System.out.println("[COLUMN_MAPPING]   DD_ARR_RADE -> " + detectedColumns.get("DD_ARR_RADE"));
    }

    /**
     * Get column index, returns empty Optional if not found
     */
    public Optional<Integer> getColumnIndex(String fieldName) {
        return Optional.ofNullable(detectedColumns.get(fieldName));
    }

    /**
     * Check if a required column was detected
     */
    public boolean isRequiredColumnPresent(String fieldName) {
        return detectedColumns.containsKey(fieldName) && requiredColumns.contains(fieldName);
    }

    /**
     * Get list of missing required columns
     */
    public List<String> getMissingRequiredColumns() {
        return new ArrayList<>();
    }

    /**
     * Get list of missing optional columns
     */
    public List<String> getMissingOptionalColumns() {
        return new ArrayList<>();
    }

    /**
     * Get mapping report for logging
     */
    public String getMappingReport() {
        StringBuilder report = new StringBuilder();
        report.append("\n=== Column Mapping Report ===\n");
        report.append("Detected columns: ").append(detectedColumns.size()).append("\n");
        
        report.append("\nMapped fields:\n");
        detectedColumns.forEach((field, index) -> 
            report.append("  ").append(field).append(" -> Column ").append(index).append("\n")
        );
        
        List<String> missing = getMissingRequiredColumns();
        if (!missing.isEmpty()) {
            report.append("\nMissing required columns:\n");
            missing.forEach(col -> report.append("  - ").append(col).append("\n"));
        }
        
        return report.toString();
    }

    private String normalizeColumnName(String name) {
        return name.trim()
            .toLowerCase()
            .replaceAll("\\s+", "_")
            .replaceAll("[^a-z0-9_]", "");
    }
}
