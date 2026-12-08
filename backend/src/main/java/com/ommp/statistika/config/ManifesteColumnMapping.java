package com.ommp.statistika.config;

import lombok.Getter;
import java.util.*;

/**
 * Manages column mapping for manifest import
 * Maps column names to entity field names for manifest-related sheets
 */
@Getter
public class ManifesteColumnMapping {

    private final Map<String, String> columnAliases = new HashMap<>();
    private final Map<String, Integer> detectedColumns = new HashMap<>();
    
    public ManifesteColumnMapping() {
        initializeColumnAliases();
    }

    private void initializeColumnAliases() {
        // Manifeste fields
        columnAliases.put("man_num", "manNum");
        columnAliases.put("man_num", "manNum");
        columnAliases.put("n_port", "nPort");
        columnAliases.put("code_type_man", "codeTypeMan");
        columnAliases.put("code_type_manifeste", "codeTypeMan");
        columnAliases.put("code_consignataire", "codeConsignataire");
        columnAliases.put("aut_code", "autCode");
        columnAliases.put("nbr_lignes", "nbrLignes");
        columnAliases.put("date_debut", "dateDebut");
        columnAliases.put("date_fin", "dateFin");
        columnAliases.put("date_manifeste", "dateManifeste");
        columnAliases.put("ref_escale", "refEscale");
        columnAliases.put("annee_escale", "anneeEscale");
        columnAliases.put("source_ttn", "sourceTTN");
        columnAliases.put("code_maj", "codeMaj");
        columnAliases.put("code_bureau", "codeBureau");
        columnAliases.put("code_entreprise", "codeEntreprise");
        columnAliases.put("date_fop_man", "dateFopMan");
        columnAliases.put("code_concessionnaire", "codeConcessionnaire");
        columnAliases.put("escale_ref", "escaleRef");
        columnAliases.put("escale", "escaleRef");
        
        // LigneManifeste fields
        columnAliases.put("code_zone", "codeZone");
        columnAliases.put("lman_id", "lmanId");
        columnAliases.put("code_fam_nsh", "codeFamNsh");
        columnAliases.put("emb_code", "embCode");
        columnAliases.put("type_op_code", "typeOpCode");
        columnAliases.put("num_rub", "numRub");
        columnAliases.put("nbr_colis", "nbrColis");
        columnAliases.put("mar_num_colis", "marNumColis");
        columnAliases.put("des_marc", "desMarc");
        columnAliases.put("nouveau_poids", "nouveauPoids");
        columnAliases.put("poids_brut", "poidsBrut");
        columnAliases.put("date_facture", "dateFacture");
        columnAliases.put("md_mar", "mdMar");
        columnAliases.put("ind", "ind");
        columnAliases.put("nouv_nbr_colis", "nouvNbrColis");
        columnAliases.put("categ_marchandise", "categMarchandise");
        columnAliases.put("nom_destinataire", "nomDestinataire");
        columnAliases.put("code_nsh", "codeNSH");
        columnAliases.put("type_marchandise", "typeMarchandise");
        
        // UniteCharge fields
        columnAliases.put("num_equi", "numEqui");
        columnAliases.put("tequip_code", "tequipCode");
        columnAliases.put("code_taille_eq", "codeTailleEq");
        columnAliases.put("tare", "tare");
        columnAliases.put("etat", "etat");
        columnAliases.put("date_etat", "dateEtat");
        columnAliases.put("ref_man", "refMan");
        columnAliases.put("chaine_etat", "chaineEtat");
        columnAliases.put("typ_man", "typMan");
        columnAliases.put("type_mar", "typeMar");
        columnAliases.put("pc", "pc");
        
        // PassagerVehicule fields
        columnAliases.put("date_saisie", "dateSaisie");
        columnAliases.put("nbr_pass_embarques", "nbrPassEmbarques");
        columnAliases.put("nbr_pass_debarques", "nbrPassDebarques");
        columnAliases.put("nbr_vehicules_montants", "nbrVehiculesMontants");
        columnAliases.put("nbr_vehicules_descendants", "nbrVehiculesDescendants");
        columnAliases.put("valide", "valide");
    }

    /**
     * Detect columns from header row, matching by name and aliases
     */
    public void detectColumns(List<String> headerRow) {
        detectedColumns.clear();
        
        System.out.println("[MANIFESTE_COLUMN_MAPPING] Raw headers from file: " + headerRow);
        
        for (int i = 0; i < headerRow.size(); i++) {
            String header = headerRow.get(i).trim().toUpperCase();
            String standardName = normalizeColumnName(header);
            
            System.out.println("[MANIFESTE_COLUMN_MAPPING] Processing header " + i + ": '" + headerRow.get(i) + "' -> normalized: '" + standardName + "'");
            
            if (columnAliases.containsKey(standardName)) {
                String fieldName = columnAliases.get(standardName);
                detectedColumns.put(fieldName, i);
                System.out.println("[MANIFESTE_COLUMN_MAPPING] Mapped to field: " + fieldName + " (column index: " + i + ")");
            } else {
                System.out.println("[MANIFESTE_COLUMN_MAPPING] No mapping found for: " + standardName);
            }
        }
    }

    /**
     * Get mapping report for logging
     */
    public String getMappingReport() {
        StringBuilder report = new StringBuilder();
        report.append("\n=== Manifeste Column Mapping Report ===\n");
        report.append("Detected columns: ").append(detectedColumns.size()).append("\n");
        
        report.append("\nMapped fields:\n");
        detectedColumns.forEach((field, index) -> 
            report.append("  ").append(field).append(" -> Column ").append(index).append("\n")
        );
        
        return report.toString();
    }

    private String normalizeColumnName(String name) {
        return name.trim()
            .toUpperCase()
            .replaceAll("\\s+", "_")
            .replaceAll("[^A-Z0-9_]", "");
    }
}
