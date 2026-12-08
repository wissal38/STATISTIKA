package com.ommp.statistika.repository;

import com.ommp.statistika.entity.Escale;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

@SpringBootTest
@TestPropertySource(locations = "classpath:application.yml")
public class EscaleQueryTest {

    @Autowired
    private EscaleRepository escaleRepository;

    @Test
    public void queryRecentEscales() {
        List<Escale> escales = escaleRepository.findAll();
        System.out.println("=== ESCALE TABLE CONTENTS ===");
        System.out.println("Total escales: " + escales.size());
        for (int i = 0; i < Math.min(10, escales.size()); i++) {
            Escale escale = escales.get(i);
            System.out.println("ID: " + escale.getId() + 
                             " | PR_CODE: " + escale.getPrCode() +
                             " | PR_AN: " + escale.getPrAn() +
                             " | PORT_NUM: " + escale.getPortNum() +
                             " | DD_ARR_RADE: " + escale.getDdArrRade() +
                             " | Port: " + (escale.getPort() != null ? escale.getPort().getCodePort() : "NULL"));
        }
        System.out.println("==============================");
    }

    @Test
    public void countDuplicateRows() {
        System.out.println("=== DUPLICATE ROW ANALYSIS ===");
        
        // Count total rows
        long total = escaleRepository.count();
        System.out.println("Total rows in escales: " + total);
        
        // Count rows for TNRAD port (test file port)
        long tnradCount = escaleRepository.countByPortNum("TNRAD");
        System.out.println("Rows with port_num = 'TNRAD': " + tnradCount);
        
        // Find duplicates by business key (PR_CODE|PR_AN|PORT_NUM|DD_ARR_RADE)
        List<Escale> tnradEscales = escaleRepository.findByPortNum("TNRAD");
        System.out.println("TNRAD escales retrieved: " + tnradEscales.size());
        
        java.util.Map<String, Integer> keyCounts = new java.util.HashMap<>();
        for (Escale escale : tnradEscales) {
            String key = (escale.getPrCode() != null ? escale.getPrCode() : "") + "|" +
                        (escale.getPrAn() != null ? escale.getPrAn() : "") + "|" +
                        (escale.getPortNum() != null ? escale.getPortNum() : "") + "|" +
                        (escale.getDdArrRade() != null ? escale.getDdArrRade() : "");
            keyCounts.put(key, keyCounts.getOrDefault(key, 0) + 1);
        }
        
        System.out.println("Duplicate keys found:");
        int duplicateCount = 0;
        for (java.util.Map.Entry<String, Integer> entry : keyCounts.entrySet()) {
            if (entry.getValue() > 1) {
                System.out.println("  Key: " + entry.getKey() + " | Count: " + entry.getValue());
                duplicateCount += entry.getValue();
            }
        }
        System.out.println("Total duplicate rows (excess beyond first occurrence): " + (duplicateCount - keyCounts.entrySet().stream().filter(e -> e.getValue() > 1).count()));
        System.out.println("==============================");
    }

    @Test
    public void identifyDuplicateRowsForCleanup() {
        System.out.println("=== IDENTIFY DUPLICATE ROWS FOR CLEANUP ===");
        
        // Find all rows with duplicate business keys (PR_CODE|PR_AN|PORT_NUM|DD_ARR_RADE)
        // This will help identify which rows to delete safely
        
        String sql = """
            SELECT pr_code, pr_an, port_num, dd_arr_rade, COUNT(*) as count, 
                   MIN(id) as keep_id, GROUP_CONCAT(id) as all_ids
            FROM escales 
            WHERE pr_code IS NOT NULL AND pr_an IS NOT NULL AND port_num IS NOT NULL AND dd_arr_rade IS NOT NULL
            GROUP BY pr_code, pr_an, port_num, dd_arr_rade 
            HAVING COUNT(*) > 1
            ORDER BY count DESC
            """;
        
        // Since we can't execute raw SQL easily through JPA, we'll use a different approach
        // Get all escales and find duplicates in Java
        List<Escale> allEscales = escaleRepository.findAll();
        System.out.println("Total escales to analyze: " + allEscales.size());
        
        java.util.Map<String, java.util.List<Long>> keyToIds = new java.util.HashMap<>();
        for (Escale escale : allEscales) {
            if (escale.getPrCode() != null && escale.getPrAn() != null && 
                escale.getPortNum() != null && escale.getDdArrRade() != null) {
                String key = escale.getPrCode() + "|" + escale.getPrAn() + "|" + 
                            escale.getPortNum() + "|" + escale.getDdArrRade();
                keyToIds.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(escale.getId());
            }
        }
        
        System.out.println("Unique business keys found: " + keyToIds.size());
        
        int totalDuplicates = 0;
        int keysWithDuplicates = 0;
        
        for (java.util.Map.Entry<String, java.util.List<Long>> entry : keyToIds.entrySet()) {
            if (entry.getValue().size() > 1) {
                keysWithDuplicates++;
                int duplicates = entry.getValue().size() - 1;
                totalDuplicates += duplicates;
                java.util.Collections.sort(entry.getValue());
                System.out.println("Key: " + entry.getKey() + " | Count: " + entry.getValue().size() + 
                                 " | Keep ID: " + entry.getValue().get(0) + 
                                 " | Delete IDs: " + entry.getValue().subList(1, entry.getValue().size()));
            }
        }
        
        System.out.println("Keys with duplicates: " + keysWithDuplicates);
        System.out.println("Total duplicate rows to delete: " + totalDuplicates);
        System.out.println("==============================================");
    }

    @Test
    public void cleanupDuplicateRows() {
        System.out.println("=== CLEANUP DUPLICATE ROWS ===");
        
        // Get all escales and find duplicates
        List<Escale> allEscales = escaleRepository.findAll();
        System.out.println("Total escales before cleanup: " + allEscales.size());
        
        java.util.Map<String, java.util.List<Long>> keyToIds = new java.util.HashMap<>();
        for (Escale escale : allEscales) {
            if (escale.getPrCode() != null && escale.getPrAn() != null && 
                escale.getPortNum() != null && escale.getDdArrRade() != null) {
                String key = escale.getPrCode() + "|" + escale.getPrAn() + "|" + 
                            escale.getPortNum() + "|" + escale.getDdArrRade();
                keyToIds.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(escale.getId());
            }
        }
        
        // Collect IDs to delete (keep the oldest ID for each duplicate group)
        java.util.List<Long> idsToDelete = new java.util.ArrayList<>();
        for (java.util.List<Long> ids : keyToIds.values()) {
            if (ids.size() > 1) {
                java.util.Collections.sort(ids);
                // Keep the first (oldest) ID, delete the rest
                idsToDelete.addAll(ids.subList(1, ids.size()));
            }
        }
        
        System.out.println("Duplicate rows identified for deletion: " + idsToDelete.size());
        
        // Delete the duplicates
        for (Long id : idsToDelete) {
            escaleRepository.deleteById(id);
        }
        
        System.out.println("Cleanup completed. Deleted " + idsToDelete.size() + " duplicate rows.");
        
        // Verify cleanup
        long remainingCount = escaleRepository.count();
        System.out.println("Total escales after cleanup: " + remainingCount);
        System.out.println("==============================");
    }

    @Autowired
    private com.ommp.statistika.repository.LigneManifesteRepository ligneManifesteRepository;

    @Autowired
    private com.ommp.statistika.repository.ManifesteRepository manifesteRepository;

    @Autowired
    private com.ommp.statistika.repository.PassagerVehiculeRepository passagerVehiculeRepository;

    @Autowired
    private com.ommp.statistika.repository.UniteChargeRepository uniteChargeRepository;

    @Autowired
    private com.ommp.statistika.repository.TypeMarchandiseRepository typeMarchandiseRepository;

    @Autowired
    private com.ommp.statistika.repository.CodeNshRepository codeNshRepository;

    @Test
    public void analyzeDataForCategories() {
        System.out.println("=== DATA MODEL ANALYSIS FOR CATEGORIES ===");
        
        // 1. Check Manifestes linked to Escales
        List<com.ommp.statistika.entity.Manifeste> allManifestes = manifesteRepository.findAll();
        System.out.println("Total manifestes: " + allManifestes.size());
        int manifestesWithEscale = 0;
        for (com.ommp.statistika.entity.Manifeste m : allManifestes) {
            if (m.getEscale() != null) {
                manifestesWithEscale++;
            }
        }
        System.out.println("Manifestes linked to escales: " + manifestesWithEscale);
        
        // 2. Check LigneManifestes
        List<com.ommp.statistika.entity.LigneManifeste> allLignes = ligneManifesteRepository.findAll();
        System.out.println("Total ligne_manifestes: " + allLignes.size());
        
        // 3. Check TypeMarchandise codes
        List<com.ommp.statistika.entity.TypeMarchandise> allTypes = typeMarchandiseRepository.findAll();
        System.out.println("Total type_marchandise codes: " + allTypes.size());
        System.out.println("TypeMarchandise codes:");
        for (com.ommp.statistika.entity.TypeMarchandise tm : allTypes) {
            System.out.println("  Code: " + tm.getCode() + " | Libelle: " + tm.getLibelle());
        }
        
        // 4. Check CodeNSH codes
        List<com.ommp.statistika.entity.CodeNSH> allNsh = codeNshRepository.findAll();
        System.out.println("Total code_nsh codes: " + allNsh.size());
        System.out.println("Sample CodeNSH codes (first 10):");
        for (int i = 0; i < Math.min(10, allNsh.size()); i++) {
            com.ommp.statistika.entity.CodeNSH nsh = allNsh.get(i);
            System.out.println("  Code: " + nsh.getCode() + " | Libelle: " + nsh.getLibelle() + " | Famille: " + nsh.getCodeFamille());
        }
        
        // 5. Check UniteCharge
        List<com.ommp.statistika.entity.UniteCharge> allUnites = uniteChargeRepository.findAll();
        System.out.println("Total unites_charge: " + allUnites.size());
        System.out.println("Sample tequipCode values (first 10):");
        for (int i = 0; i < Math.min(10, allUnites.size()); i++) {
            com.ommp.statistika.entity.UniteCharge uc = allUnites.get(i);
            System.out.println("  NumEqui: " + uc.getNumEqui() + " | tequipCode: " + uc.getTequipCode() + " | typMan: " + uc.getTypMan());
        }
        
        // 6. Check PassagerVehicule
        List<com.ommp.statistika.entity.PassagerVehicule> allPassagers = passagerVehiculeRepository.findAll();
        System.out.println("Total passager_vehicule: " + allPassagers.size());
        int passagersWithEscale = 0;
        for (com.ommp.statistika.entity.PassagerVehicule pv : allPassagers) {
            if (pv.getEscale() != null) {
                passagersWithEscale++;
            }
        }
        System.out.println("PassagerVehicule linked to escales: " + passagersWithEscale);
        
        // 7. Sample LigneManifeste data to understand structure
        System.out.println("Sample LigneManifeste data (first 5):");
        for (int i = 0; i < Math.min(5, allLignes.size()); i++) {
            com.ommp.statistika.entity.LigneManifeste lm = allLignes.get(i);
            System.out.println("  ID: " + lm.getLcId() + 
                             " | TypeMarchandise: " + (lm.getTypeMarchandise() != null ? lm.getTypeMarchandise().getCode() : "NULL") +
                             " | CodeNSH: " + (lm.getCodeNSH() != null ? lm.getCodeNSH().getCode() : "NULL") +
                             " | PoidsBrut: " + lm.getPoidsBrut() +
                             " | CategMarchandise: " + lm.getCategMarchandise());
        }
        
        System.out.println("==========================================");
    }
}
