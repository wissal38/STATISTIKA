package com.ommp.statistika.service.impl;

import com.ommp.statistika.config.ManifesteColumnMapping;
import com.ommp.statistika.dto.ErreurLigne;
import com.ommp.statistika.dto.ImportResponse;
import com.ommp.statistika.entity.*;
import com.ommp.statistika.repository.*;
import com.ommp.statistika.security.UserPrincipal;
import com.ommp.statistika.service.ManifesteImportService;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class ManifesteImportServiceImpl implements ManifesteImportService {

    private final ManifesteRepository manifesteRepository;
    private final LigneManifesteRepository ligneManifesteRepository;
    private final UniteChargeRepository uniteChargeRepository;
    private final PassagerVehiculeRepository passagerVehiculeRepository;
    private final EscaleRepository escaleRepository;
    private final TypeMarchandiseRepository typeMarchandiseRepository;
    private final CodeNshRepository codeNshRepository;
    private final ConsignataireRepository consignataireRepository;

    public ManifesteImportServiceImpl(
            ManifesteRepository manifesteRepository,
            LigneManifesteRepository ligneManifesteRepository,
            UniteChargeRepository uniteChargeRepository,
            PassagerVehiculeRepository passagerVehiculeRepository,
            EscaleRepository escaleRepository,
            TypeMarchandiseRepository typeMarchandiseRepository,
            CodeNshRepository codeNshRepository,
            ConsignataireRepository consignataireRepository) {
        this.manifesteRepository = manifesteRepository;
        this.ligneManifesteRepository = ligneManifesteRepository;
        this.uniteChargeRepository = uniteChargeRepository;
        this.passagerVehiculeRepository = passagerVehiculeRepository;
        this.escaleRepository = escaleRepository;
        this.typeMarchandiseRepository = typeMarchandiseRepository;
        this.codeNshRepository = codeNshRepository;
        this.consignataireRepository = consignataireRepository;
    }

    @Override
    @Transactional
    public ImportResponse importManifeste(MultipartFile file, UserPrincipal principal) {
        ImportResponse response = new ImportResponse();

        if (file == null || file.isEmpty()) {
            response.getErreurs().add(new ErreurLigne(0, "Aucun fichier fourni"));
            return response;
        }

        try {
            byte[] fileBytes = file.getBytes();
            try (InputStream workbookInput = new ByteArrayInputStream(fileBytes)) {
                return importWorkbookFile(workbookInput, principal, response);
            }
        } catch (Exception ex) {
            response.getErreurs().add(new ErreurLigne(0, "Impossible de lire le fichier : " + ex.getMessage()));
            System.err.println("Erreur lors de l'import manifeste : " + ex.getMessage());
            ex.printStackTrace();
            return response;
        }
    }

    private ImportResponse importWorkbookFile(InputStream inputStream, UserPrincipal principal, ImportResponse response) throws IOException {
        Workbook workbook = WorkbookFactory.create(inputStream);
        
        Map<String, Integer> sheetIndices = new HashMap<>();
        
        // Find sheet indices
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            String sheetName = workbook.getSheetName(i).trim();
            sheetIndices.put(sheetName.toLowerCase(), i);
            System.out.println("[MANIFESTE_IMPORT] Found sheet: " + sheetName + " at index " + i);
        }
        
        // Process each sheet if present
        if (sheetIndices.containsKey("manifestes")) {
            processManifestesSheet(workbook.getSheetAt(sheetIndices.get("manifestes")), response, principal);
        } else {
            response.getAvertissements().add("Feuille 'Manifestes' non trouvée - ignorée");
        }
        
        if (sheetIndices.containsKey("lignes manifestes")) {
            processLignesManifestesSheet(workbook.getSheetAt(sheetIndices.get("lignes manifestes")), response);
        } else {
            response.getAvertissements().add("Feuille 'Lignes Manifestes' non trouvée - ignorée");
        }
        
        if (sheetIndices.containsKey("unites charge")) {
            processUnitesChargeSheet(workbook.getSheetAt(sheetIndices.get("unites charge")), response);
        } else {
            response.getAvertissements().add("Feuille 'Unites Charge' non trouvée - ignorée");
        }
        
        if (sheetIndices.containsKey("passagers")) {
            processPassagersSheet(workbook.getSheetAt(sheetIndices.get("passagers")), response, principal);
        } else {
            response.getAvertissements().add("Feuille 'Passagers' non trouvée - ignorée");
        }
        
        workbook.close();
        return response;
    }

    private void processManifestesSheet(Sheet sheet, ImportResponse response, UserPrincipal principal) {
        System.out.println("[MANIFESTE_IMPORT] Processing Manifestes sheet");
        ManifesteColumnMapping columnMapping = new ManifesteColumnMapping();
        Set<String> seenManifestes = new HashSet<>();
        
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            response.getErreurs().add(new ErreurLigne(0, "En-tête de feuille Manifestes introuvable"));
            return;
        }
        
        List<String> headers = extractHeaders(headerRow);
        columnMapping.detectColumns(headers);
        response.setMappingReport(columnMapping.getMappingReport());
        
        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null || isRowEmpty(row)) {
                continue;
            }
            
            response.setTotalLignes(response.getTotalLignes() + 1);
            
            try {
                Map<String, Object> rowData = extractRowData(row, columnMapping, headers);
                
                // Duplicate check within batch
                String manNum = cleanText(rowData.get("manNum"));
                if (manNum == null || manNum.isEmpty()) {
                    response.setRejetees(response.getRejetees() + 1);
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, "manNum manquant"));
                    continue;
                }
                
                if (seenManifestes.contains(manNum)) {
                    response.setRejetees(response.getRejetees() + 1);
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, "Doublon détecté dans le fichier: " + manNum));
                    continue;
                }
                seenManifestes.add(manNum);
                
                // Duplicate check against database
                if (manifesteRepository.existsByManNum(manNum)) {
                    response.setRejetees(response.getRejetees() + 1);
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, "Manifeste existe déjà dans la base: " + manNum));
                    continue;
                }
                
                // Build Manifeste entity
                Manifeste manifeste = buildManifeste(rowData, rowIndex + 1, response);
                if (manifeste == null) {
                    response.setRejetees(response.getRejetees() + 1);
                    continue;
                }
                manifesteRepository.save(manifeste);
                response.setImportees(response.getImportees() + 1);
                
            } catch (Exception ex) {
                response.setRejetees(response.getRejetees() + 1);
                response.getErreurs().add(new ErreurLigne(rowIndex + 1, "Erreur: " + ex.getMessage()));
                ex.printStackTrace();
            }
        }
    }

    private void processLignesManifestesSheet(Sheet sheet, ImportResponse response) {
        System.out.println("[MANIFESTE_IMPORT] Processing Lignes Manifestes sheet");
        ManifesteColumnMapping columnMapping = new ManifesteColumnMapping();
        
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            response.getErreurs().add(new ErreurLigne(0, "En-tête de feuille Lignes Manifestes introuvable"));
            return;
        }
        
        List<String> headers = extractHeaders(headerRow);
        columnMapping.detectColumns(headers);
        
        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null || isRowEmpty(row)) {
                continue;
            }
            
            try {
                Map<String, Object> rowData = extractRowData(row, columnMapping, headers);
                
                String manNum = cleanText(rowData.get("manNum"));
                if (manNum == null || manNum.isEmpty()) {
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, "manNum manquant pour ligne manifeste"));
                    continue;
                }
                
                // Find parent manifeste
                Manifeste manifeste = manifesteRepository.findByManNum(manNum).orElse(null);
                if (manifeste == null) {
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, "Manifeste parent non trouvé: " + manNum));
                    continue;
                }
                
                // Build LigneManifeste entity
                LigneManifeste ligne = buildLigneManifeste(rowData, manifeste, rowIndex + 1, response);
                ligneManifesteRepository.save(ligne);
                
            } catch (Exception ex) {
                response.getErreurs().add(new ErreurLigne(rowIndex + 1, "Erreur ligne manifeste: " + ex.getMessage()));
                ex.printStackTrace();
            }
        }
    }

    private void processUnitesChargeSheet(Sheet sheet, ImportResponse response) {
        System.out.println("[MANIFESTE_IMPORT] Processing Unites Charge sheet");
        ManifesteColumnMapping columnMapping = new ManifesteColumnMapping();
        
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            response.getErreurs().add(new ErreurLigne(0, "En-tête de feuille Unites Charge introuvable"));
            return;
        }
        
        List<String> headers = extractHeaders(headerRow);
        columnMapping.detectColumns(headers);
        
        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null || isRowEmpty(row)) {
                continue;
            }
            
            try {
                Map<String, Object> rowData = extractRowData(row, columnMapping, headers);
                
                String manNum = cleanText(rowData.get("manNum"));
                String lmanId = cleanText(rowData.get("lmanId"));
                
                if (manNum == null || manNum.isEmpty()) {
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, "manNum manquant pour unité charge"));
                    continue;
                }
                
                // Find parent manifeste and ligne
                Manifeste manifeste = manifesteRepository.findByManNum(manNum).orElse(null);
                if (manifeste == null) {
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, "Manifeste parent non trouvé: " + manNum));
                    continue;
                }
                
                LigneManifeste ligne = null;
                if (lmanId != null && !lmanId.isEmpty()) {
                    ligne = ligneManifesteRepository.findByLmanId(lmanId).orElse(null);
                }
                
                if (ligne == null && manifeste.getLignes() != null && !manifeste.getLignes().isEmpty()) {
                    ligne = manifeste.getLignes().get(0); // Default to first ligne if not specified
                }
                
                if (ligne == null) {
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, "Ligne manifeste parent non trouvée"));
                    continue;
                }
                
                // Build UniteCharge entity
                UniteCharge unite = buildUniteCharge(rowData, rowIndex + 1, response);
                
                // Check if already exists
                if (!uniteChargeRepository.existsById(unite.getNumEqui())) {
                    uniteChargeRepository.save(unite);
                    
                    // Create junction table entry
                    LigneManifesteUniteCharge junction = LigneManifesteUniteCharge.builder()
                        .ligneManifeste(ligne)
                        .uniteCharge(unite)
                        .manId(manifeste.getManId())
                        .build();
                    
                    ligne.getUnitesCharge().add(junction);
                    ligneManifesteRepository.save(ligne);
                }
                
            } catch (Exception ex) {
                response.getErreurs().add(new ErreurLigne(rowIndex + 1, "Erreur unité charge: " + ex.getMessage()));
                ex.printStackTrace();
            }
        }
    }

    private void processPassagersSheet(Sheet sheet, ImportResponse response, UserPrincipal principal) {
        System.out.println("[MANIFESTE_IMPORT] Processing Passagers sheet");
        ManifesteColumnMapping columnMapping = new ManifesteColumnMapping();
        
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            response.getErreurs().add(new ErreurLigne(0, "En-tête de feuille Passagers introuvable"));
            return;
        }
        
        List<String> headers = extractHeaders(headerRow);
        columnMapping.detectColumns(headers);
        
        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null || isRowEmpty(row)) {
                continue;
            }
            
            try {
                Map<String, Object> rowData = extractRowData(row, columnMapping, headers);
                
                String escaleRef = cleanText(rowData.get("escaleRef"));
                if (escaleRef == null || escaleRef.isEmpty()) {
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, "escaleRef manquant pour passager"));
                    continue;
                }
                
                // Find escale by numPasseport or PR_CODE
                Escale escale = escaleRepository.findByNumPasseport(escaleRef)
                    .orElse(escaleRepository.findByPrCode(escaleRef).orElse(null));
                
                if (escale == null) {
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, "Escale non trouvée: " + escaleRef));
                    continue;
                }
                
                // Build PassagerVehicule entity
                PassagerVehicule passager = buildPassagerVehicule(rowData, escale, rowIndex + 1, response);
                passagerVehiculeRepository.save(passager);
                
            } catch (Exception ex) {
                response.getErreurs().add(new ErreurLigne(rowIndex + 1, "Erreur passager: " + ex.getMessage()));
                ex.printStackTrace();
            }
        }
    }

    private Manifeste buildManifeste(Map<String, Object> rowData, int lineNumber, ImportResponse response) {
        String manNum = cleanText(rowData.get("manNum"));
        if (manNum == null || manNum.isEmpty()) {
            response.getErreurs().add(new ErreurLigne(lineNumber, "manNum est obligatoire"));
            return null;
        }
        
        String escaleRef = cleanText(rowData.get("escaleRef"));
        Escale escale = null;
        if (escaleRef != null && !escaleRef.isEmpty()) {
            escale = escaleRepository.findByNumPasseport(escaleRef)
                .orElse(escaleRepository.findByPrCode(escaleRef).orElse(null));
            if (escale == null) {
                response.getAvertissements().add("Escale non trouvée pour référence: " + escaleRef);
            }
        }
        
        String consignataireRef = cleanText(rowData.get("codeConsignataire"));
        Consignataire consignataire = null;
        if (consignataireRef != null && !consignataireRef.isEmpty()) {
            consignataire = consignataireRepository.findByCodeConsg(consignataireRef).orElse(null);
        }
        
        return Manifeste.builder()
            .manNum(manNum)
            .nPort(cleanText(rowData.get("nPort")))
            .codeTypeMan(cleanText(rowData.get("codeTypeMan")))
            .codeConsignataire(cleanText(rowData.get("codeConsignataire")))
            .autCode(cleanText(rowData.get("autCode")))
            .nbrLignes(parseInteger(rowData.get("nbrLignes")))
            .dateDebut(parseDate(rowData.get("dateDebut")))
            .dateFin(parseDate(rowData.get("dateFin")))
            .dateManifeste(parseDate(rowData.get("dateManifeste")))
            .refEscale(cleanText(rowData.get("refEscale")))
            .anneeEscale(parseInteger(rowData.get("anneeEscale")))
            .sourceTTN(parseBoolean(rowData.get("sourceTTN")))
            .codeMaj(cleanText(rowData.get("codeMaj")))
            .codeBureau(cleanText(rowData.get("codeBureau")))
            .codeEntreprise(cleanText(rowData.get("codeEntreprise")))
            .dateFopMan(parseDate(rowData.get("dateFopMan")))
            .codeConcessionnaire(cleanText(rowData.get("codeConcessionnaire")))
            .escale(escale)
            .consignataire(consignataire)
            .build();
    }

    private LigneManifeste buildLigneManifeste(Map<String, Object> rowData, Manifeste manifeste, int lineNumber, ImportResponse response) {
        String codeNSH = cleanText(rowData.get("codeNSH"));
        CodeNSH nsh = null;
        if (codeNSH != null && !codeNSH.isEmpty()) {
            nsh = codeNshRepository.findById(codeNSH).orElse(null);
        }
        
        String typeMarchandiseCode = cleanText(rowData.get("typeMarchandise"));
        TypeMarchandise typeMarchandise = null;
        if (typeMarchandiseCode != null && !typeMarchandiseCode.isEmpty()) {
            typeMarchandise = typeMarchandiseRepository.findById(typeMarchandiseCode).orElse(null);
        }
        
        return LigneManifeste.builder()
            .manifeste(manifeste)
            .codeZone(cleanText(rowData.get("codeZone")))
            .lmanId(cleanText(rowData.get("lmanId")))
            .codeFamNsh(cleanText(rowData.get("codeFamNsh")))
            .embCode(cleanText(rowData.get("embCode")))
            .typeOpCode(cleanText(rowData.get("typeOpCode")))
            .numRub(parseInteger(rowData.get("numRub")))
            .nbrColis(parseInteger(rowData.get("nbrColis")))
            .marNumColis(cleanText(rowData.get("marNumColis")))
            .desMarc(cleanText(rowData.get("desMarc")))
            .nouveauPoids(parseDouble(rowData.get("nouveauPoids")))
            .poidsBrut(parseDouble(rowData.get("poidsBrut")))
            .dateFacture(parseDate(rowData.get("dateFacture")))
            .mdMar(parseBoolean(rowData.get("mdMar")))
            .ind(cleanText(rowData.get("ind")))
            .nouvNbrColis(parseInteger(rowData.get("nouvNbrColis")))
            .codeMaj(cleanText(rowData.get("codeMaj")))
            .categMarchandise(cleanText(rowData.get("categMarchandise")))
            .nomDestinataire(cleanText(rowData.get("nomDestinataire")))
            .codeNSH(nsh)
            .typeMarchandise(typeMarchandise)
            .build();
    }

    private UniteCharge buildUniteCharge(Map<String, Object> rowData, int lineNumber, ImportResponse response) {
        String numEqui = cleanText(rowData.get("numEqui"));
        if (numEqui == null || numEqui.isEmpty()) {
            response.getErreurs().add(new ErreurLigne(lineNumber, "numEqui est obligatoire"));
            return null;
        }
        
        return UniteCharge.builder()
            .numEqui(numEqui)
            .tequipCode(cleanText(rowData.get("tequipCode")))
            .codeZone(cleanText(rowData.get("codeZone")))
            .codeTailleEq(cleanText(rowData.get("codeTailleEq")))
            .tare(parseDouble(rowData.get("tare")))
            .etat(cleanText(rowData.get("etat")))
            .dateEtat(parseDateTime(rowData.get("dateEtat")))
            .refMan(cleanText(rowData.get("refMan")))
            .chaineEtat(cleanText(rowData.get("chaineEtat")))
            .typMan(cleanText(rowData.get("typMan")))
            .typeMar(cleanText(rowData.get("typeMar")))
            .pc(cleanText(rowData.get("pc")))
            .build();
    }

    private PassagerVehicule buildPassagerVehicule(Map<String, Object> rowData, Escale escale, int lineNumber, ImportResponse response) {
        return PassagerVehicule.builder()
            .escale(escale)
            .dateSaisie(parseDate(rowData.get("dateSaisie")))
            .nbrPassEmbarques(parseInteger(rowData.get("nbrPassEmbarques")))
            .nbrPassDebarques(parseInteger(rowData.get("nbrPassDebarques")))
            .nbrVehiculesMontants(parseInteger(rowData.get("nbrVehiculesMontants")))
            .nbrVehiculesDescendants(parseInteger(rowData.get("nbrVehiculesDescendants")))
            .valide(parseBoolean(rowData.get("valide")) != null ? parseBoolean(rowData.get("valide")) : false)
            .build();
    }

    // Helper methods
    private List<String> extractHeaders(Row headerRow) {
        List<String> headers = new ArrayList<>();
        for (Cell cell : headerRow) {
            headers.add(getCellValueAsString(cell));
        }
        return headers;
    }

    private Map<String, Object> extractRowData(Row row, ManifesteColumnMapping columnMapping, List<String> headers) {
        Map<String, Object> data = new HashMap<>();
        
        for (Map.Entry<String, Integer> entry : columnMapping.getDetectedColumns().entrySet()) {
            String fieldName = entry.getKey();
            int colIndex = entry.getValue();
            
            Cell cell = row.getCell(colIndex);
            Object value = getCellValue(cell);
            if (value != null) {
                data.put(fieldName, value);
            }
        }
        
        return data;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case BLANK -> "";
            default -> cell.toString().trim();
        };
    }

    private Object getCellValue(Cell cell) {
        if (cell == null) return null;
        
        return switch (cell.getCellType()) {
            case STRING -> {
                String val = cell.getStringCellValue().trim();
                yield val.isEmpty() ? null : val;
            }
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue();
                } else {
                    yield cell.getNumericCellValue();
                }
            }
            case BOOLEAN -> cell.getBooleanCellValue();
            case BLANK -> null;
            default -> {
                String val = cell.toString().trim();
                yield val.isEmpty() ? null : val;
            }
        };
    }

    private String cleanText(Object value) {
        if (value == null) return null;
        String text = value.toString().trim();
        return text.isEmpty() ? null : text;
    }

    private Integer parseInteger(Object value) {
        if (value == null) return null;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Double) return ((Double) value).intValue();
        try {
            return Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double parseDouble(Object value) {
        if (value == null) return null;
        if (value instanceof Double) return (Double) value;
        if (value instanceof Integer) return ((Integer) value).doubleValue();
        try {
            return Double.parseDouble(value.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Boolean parseBoolean(Object value) {
        if (value == null) return null;
        if (value instanceof Boolean) return (Boolean) value;
        String text = value.toString().trim().toLowerCase();
        return text.equals("true") || text.equals("1") || text.equals("oui");
    }

    private LocalDate parseDate(Object value) {
        if (value == null) return null;
        if (value instanceof LocalDate) return (LocalDate) value;
        if (value instanceof java.time.LocalDateTime) return ((java.time.LocalDateTime) value).toLocalDate();
        
        String text = value.toString().trim();
        if (text.isEmpty()) return null;
        
        try {
            return LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            try {
                return LocalDate.parse(text, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (DateTimeParseException e2) {
                return null;
            }
        }
    }

    private java.time.LocalDateTime parseDateTime(Object value) {
        if (value == null) return null;
        if (value instanceof java.time.LocalDateTime) return (java.time.LocalDateTime) value;
        if (value instanceof LocalDate) return ((LocalDate) value).atStartOfDay();
        
        String text = value.toString().trim();
        if (text.isEmpty()) return null;
        
        try {
            return java.time.LocalDateTime.parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException e) {
            LocalDate date = parseDate(value);
            return date != null ? date.atStartOfDay() : null;
        }
    }

    private boolean isRowEmpty(Row row) {
        for (Cell cell : row) {
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = getCellValueAsString(cell);
                if (!value.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }
}
