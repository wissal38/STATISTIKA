package com.ommp.statistika.service.impl;

import com.ommp.statistika.config.ColumnMapping;
import com.ommp.statistika.dto.ErreurLigne;
import com.ommp.statistika.dto.ImportResponse;
import com.ommp.statistika.dto.KpiStatistiques;
import com.ommp.statistika.entity.Escale;
import com.ommp.statistika.entity.Port;
import com.ommp.statistika.exception.ImportValidationException;
import com.ommp.statistika.repository.EscaleRepository;
import com.ommp.statistika.repository.PortRepository;
import com.ommp.statistika.repository.UtilisateurRepository;
import com.ommp.statistika.security.UserPrincipal;
import com.ommp.statistika.service.DataImportService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class DataImportServiceImpl implements DataImportService {

    private final EscaleRepository escaleRepository;
    private final PortRepository portRepository;
    private final UtilisateurRepository utilisateurRepository;

    public DataImportServiceImpl(
            EscaleRepository escaleRepository,
            PortRepository portRepository,
            UtilisateurRepository utilisateurRepository) {
        this.escaleRepository = escaleRepository;
        this.portRepository = portRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // Helper to add a detailed error entry
    private void addDetailedError(ImportResponse response, int ligne, String message, Map<String, Object> rowData, String champ, Object valeur, String code) {
        try {
            com.ommp.statistika.dto.DetailedErreurLigne d = new com.ommp.statistika.dto.DetailedErreurLigne(ligne, message, champ, valeur, rowData, code);
            response.getDetailedErreurs().add(d);
        } catch (Exception ignored) {
        }
    }

    @Override
    public ImportResponse importFileWithPeriod(MultipartFile file, String dateDebut, String dateFin, com.ommp.statistika.security.UserPrincipal principal) {
        ImportResponse response = new ImportResponse();

        // Validate input parameters
        if (file == null || file.isEmpty()) {
            response.getErreurs().add(new ErreurLigne(0, "Aucun fichier fourni"));
            addDetailedError(response, 0, "Aucun fichier fourni", null, null, null, "NO_FILE");
            return response;
        }

        if (dateDebut == null || dateDebut.trim().isEmpty()) {
            response.getErreurs().add(new ErreurLigne(0, "Date de début manquante"));
            addDetailedError(response, 0, "Date de début manquante", null, "dateDebut", dateDebut, "MISSING_PARAM");
            return response;
        }

        if (dateFin == null || dateFin.trim().isEmpty()) {
            response.getErreurs().add(new ErreurLigne(0, "Date de fin manquante"));
            addDetailedError(response, 0, "Date de fin manquante", null, "dateFin", dateFin, "MISSING_PARAM");
            return response;
        }

        try {
            byte[] fileBytes = file.getBytes();
            try (InputStream workbookInput = new ByteArrayInputStream(fileBytes)) {
                return importWorkbookFile(workbookInput, dateDebut, dateFin, principal);
            }
        } catch (Exception ex) {
            try {
                byte[] fileBytes = file.getBytes();
                try (InputStream csvInput = new ByteArrayInputStream(fileBytes)) {
                    return importCsvFile(csvInput, dateDebut, dateFin, principal);
                }
            } catch (Exception ioEx) {
                response.getErreurs().add(new ErreurLigne(0, "Impossible de lire le fichier : " + ioEx.getMessage()));
                addDetailedError(response, 0, "Impossible de lire le fichier", null, null, ioEx.getMessage(), "IO_ERROR");
                System.err.println("Erreur lors du fallback CSV : " + ioEx.getMessage());
                ioEx.printStackTrace();
                return response;
            }
        }
    }

    private ImportResponse importWorkbookFile(InputStream inputStream, String dateDebut, String dateFin, com.ommp.statistika.security.UserPrincipal principal) throws IOException {
        ImportResponse response = new ImportResponse();
        ColumnMapping columnMapping = new ColumnMapping();
        Set<String> seenRows = new HashSet<>();
        Map<String, Integer> colonnesStatistiques = new HashMap<>();
        Map<String, List<Object>> colonnesValeurs = new HashMap<>();
        Map<String, List<Integer>> colonnesLignesManquantes = new HashMap<>();
        Map<String, Integer> valeursRemplaceesParColonne = new HashMap<>();
        int valeursManquantesRemplacees = 0;
        int doublonsElimines = 0;

        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                response.getErreurs().add(new ErreurLigne(0, "La première feuille est introuvable"));
                addDetailedError(response, 0, "La première feuille est introuvable", null, null, null, "NO_SHEET");
                return response;
            }

            // Process header row
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                response.getErreurs().add(new ErreurLigne(0, "En-tête du fichier introuvable"));
                addDetailedError(response, 0, "En-tête du fichier introuvable", null, null, null, "NO_HEADER");
                return response;
            }

            List<String> headers = extractHeaders(headerRow);
            columnMapping.detectColumns(headers);
            response.setMappingReport(columnMapping.getMappingReport());

            // Use raw headers for statistics if mapping fails
            boolean useRawHeaders = columnMapping.getDetectedColumns().isEmpty();
            System.out.println("Using raw headers for statistics: " + useRawHeaders);

            // Validate required columns
            List<String> missingRequired = columnMapping.getMissingRequiredColumns();
            if (!missingRequired.isEmpty()) {
                String missingList = String.join(", ", missingRequired);
                response.getAvertissements().add("Colonnes obligatoires manquantes : " + missingList + ". Chaque ligne sera validée individuellement.");
            }

            List<String> missingOptional = columnMapping.getMissingOptionalColumns();
            if (!missingOptional.isEmpty()) {
                String missingList = String.join(", ", missingOptional);
                response.getAvertissements().add("Colonnes optionnelles manquantes : " + missingList);
            }

            System.out.println(response.getMappingReport());

            // Process data rows in two passes: first collect values, then impute and import
            List<Map<String, Object>> parsedRows = new ArrayList<>();
            List<Integer> parsedRowNumbers = new ArrayList<>();

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isRowEmpty(row)) {
                    continue;
                }

                response.setTotalLignes(response.getTotalLignes() + 1);

                Map<String, Object> rowData = null;
                try {
                    rowData = extractRowData(row, columnMapping, useRawHeaders, headers);
                    if (!isRowAllowedForCurrentUser(resolveRowPortCode(rowData), principal)) {
                        response.setRejetees(response.getRejetees() + 1);
                        String errorMsg = portAuthorizationErrorMessage(cleanText(rowData.get("PORT_NUM")), principal);
                        response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                        addDetailedError(response, rowIndex + 1, errorMsg, rowData, "PORT_NUM",
                                rowData.get("PORT_NUM"), "PORT_NOT_AUTHORIZED");
                        continue;
                    }

                    parsedRows.add(rowData);
                    parsedRowNumbers.add(rowIndex);

                    // Collect per-column values for type detection
                    mettreAJourStatistiquesColonnes(rowData, columnMapping, colonnesStatistiques, rowIndex, colonnesValeurs, colonnesLignesManquantes, useRawHeaders, headers);
                } catch (Exception ex) {
                        response.setRejetees(response.getRejetees() + 1);
                        String errorMsg = "Erreur lors du traitement : " + ex.getClass().getSimpleName() + " - " + ex.getMessage();
                        response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                        addDetailedError(response, rowIndex + 1, errorMsg, rowData, null, null, "ROW_EXCEPTION");
                        System.err.println("Line " + (rowIndex + 1) + " rejected (exception): " + errorMsg + " | Row data: " + rowData);
                        ex.printStackTrace();
                }
            }

            // Calculate column types before imputation
            Map<String, String> columnTypes = new java.util.HashMap<>();
            for (Map.Entry<String, List<Object>> entry : colonnesValeurs.entrySet()) {
                String columnName = entry.getKey();
                List<Object> values = entry.getValue();
                String columnType = determinerTypeDonnees(columnName, values);
                columnTypes.put(columnName, columnType);
            }

            // Perform imputation and import with the computed column types
            for (int i = 0; i < parsedRows.size(); i++) {
                Map<String, Object> rowData = parsedRows.get(i);
                int rowIndex = parsedRowNumbers.get(i);

                try {
                    int valeursRemplaceesLigne = nettoyerDonneesManquantes(rowData, columnMapping, colonnesValeurs,
                            columnTypes, headers, valeursRemplaceesParColonne);
                    valeursManquantesRemplacees += valeursRemplaceesLigne;

                    String rowKey = com.ommp.statistika.service.impl.DataCleaner.generateRowKey(rowData);
                    
                    // Check for duplicates within current batch (optimization)
                    if (rowKey != null) {
                        if (seenRows.contains(rowKey)) {
                            doublonsElimines++;
                            response.setRejetees(response.getRejetees() + 1);
                            String errorMsg = "Doublon détecté : cette escale a déjà été importée (même fichier)";
                            response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                            addDetailedError(response, rowIndex + 1, errorMsg, rowData, null, null, "DUPLICATE_BATCH");
                            System.err.println("Line " + (rowIndex + 1) + " rejected: " + errorMsg + " | Row data: " + rowData);
                            continue;
                        }
                        seenRows.add(rowKey);
                    } else {
                        System.out.println("[DUPLICATE_CHECK] Row " + (rowIndex + 1) + " has no business key, skipping duplicate detection.");
                    }

                    // Check for duplicates in database - DISABLED for testing
                    /*
                    String prCode = cleanText(rowData.get("PR_CODE"));
                                        String portNum = cleanText(rowData.get("PORT_NUM"));
                                        LocalDate ddArrRade = null;
                                        try {
                                            ddArrRade = parseDateValue(rowData.get("DD_ARR_RADE"));
                                        } catch (Exception e) {
                                            // Date parsing will be handled in validateAndBuildEscale
                                        }
                                        
                                        if (prCode != null && prAn != null && portNum != null && ddArrRade != null) {
                                            boolean existsInDb = escaleRepository.existsByBusinessKey(prCode, prAn, portNum, ddArrRade);
                                            if (existsInDb) {
                                                response.setRejetees(response.getRejetees() + 1);
                                                String errorMsg = "Doublon détecté : cette escale existe déjà dans la base de données";
                                                response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                                                System.err.println("Line " + (rowIndex + 1) + " rejected: " + errorMsg + " | Row data: " + rowData);
                                                continue;
                                            }
                                        }
                    */
                    Escale escale = validateAndBuildEscale(rowData, rowIndex + 1, columnMapping, response, principal);
                    System.out.println("Line " + (rowIndex + 1) + " validated successfully | DD_ARR_RADE: " + escale.getDdArrRade());

                    // Check if within date range - DISABLED for now to allow all imports
                    // if (escale.getDdArrRade() != null) {
                    //     if (escale.getDdArrRade().isBefore(startDate) || escale.getDdArrRade().isAfter(endDate)) {
                    //         response.setRejetees(response.getRejetees() + 1);
                    //         String errorMsg = "L'escale n'est pas dans la période spécifiée (" + dateDebut + " - " + dateFin + ") | Date: " + escale.getDdArrRade();
                    //         response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                    //         System.err.println("Line " + (rowIndex + 1) + " rejected: " + errorMsg);
                    //         continue;
                    //     }
                    // }

                    escaleRepository.save(escale);
                    response.setImportees(response.getImportees() + 1);
                } catch (ImportValidationException ex) {
                    response.setRejetees(response.getRejetees() + 1);
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, ex.getMessage()));
                    addDetailedError(response, rowIndex + 1, ex.getMessage(), rowData, null, null, "VALIDATION_ERROR");
                    System.err.println("Line " + (rowIndex + 1) + " rejected (validation): " + ex.getMessage() + " | Row data: " + rowData);
                } catch (Exception ex) {
                    response.setRejetees(response.getRejetees() + 1);
                    String errorMsg = "Erreur lors du traitement : " + ex.getClass().getSimpleName() + " - " + ex.getMessage();
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                    System.err.println("Line " + (rowIndex + 1) + " rejected (exception): " + errorMsg + " | Row data: " + rowData);
                    ex.printStackTrace();
                }
            }

            // Générer les KPI statistiques
            KpiStatistiques kpi = genererKpiStatistiques(response, colonnesStatistiques, valeursManquantesRemplacees,
                    valeursRemplaceesParColonne, parsedRows.size(), doublonsElimines, colonnesValeurs,
                    colonnesLignesManquantes);
            response.setKpiStatistiques(kpi);

        } catch (Exception ex) {
            System.err.println("Erreur Excel: " + ex.getMessage());
            ex.printStackTrace();
            throw new IOException("Impossible d'ouvrir le fichier comme workbook Excel", ex);
        }

        return response;
    }

    private List<String> extractHeaders(Row headerRow) {
        List<String> headers = new ArrayList<>();
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            headers.add(cell != null ? cell.getStringCellValue() : "");
        }
        return headers;
    }

    private Map<String, Object> extractRowData(Row row, ColumnMapping columnMapping, boolean useRawHeaders, List<String> headers) {
        Map<String, Object> data = new HashMap<>();

        if (useRawHeaders) {
            // Use raw headers for data extraction when mapping fails
            for (int i = 0; i < headers.size(); i++) {
                String headerName = headers.get(i);
                Cell cell = row.getCell(i);
                Object value = getCellValue(cell);
                if (value != null) {
                    data.put(headerName, value);
                    if (headerName.equalsIgnoreCase("PORT_NUM")) {
                        System.out.println("[EXTRACT_ROW_DATA] Raw headers - PORT_NUM found at column " + i + ", value: " + value);
                    }
                }
            }
        } else {
            // Use mapped columns for data extraction
            for (Map.Entry<String, Integer> entry : columnMapping.getDetectedColumns().entrySet()) {
                String fieldName = entry.getKey();
                int colIndex = entry.getValue();

                Cell cell = row.getCell(colIndex);
                Object value = getCellValue(cell);
                if (value != null) {
                    data.put(fieldName, value);
                    if (fieldName.equals("PORT_NUM")) {
                        System.out.println("[EXTRACT_ROW_DATA] Mapped columns - PORT_NUM found at column " + colIndex + ", value: " + value);
                    }
                } else {
                    if (fieldName.equals("PORT_NUM")) {
                        System.out.println("[EXTRACT_ROW_DATA] Mapped columns - PORT_NUM at column " + colIndex + " has null value");
                    }
                }
            }
        }

        return data;
    }

    private Map<String, Object> extractRowData(String[] values, ColumnMapping columnMapping, boolean useRawHeaders, List<String> headers) {
        Map<String, Object> data = new HashMap<>();

        if (useRawHeaders) {
            // Use raw headers for data extraction when mapping fails
            for (int i = 0; i < headers.size() && i < values.length; i++) {
                String headerName = headers.get(i);
                String rawValue = values[i].trim();
                if (!rawValue.isEmpty()) {
                    data.put(headerName, rawValue);
                }
            }
        } else {
            // Use mapped columns for data extraction
            for (Map.Entry<String, Integer> entry : columnMapping.getDetectedColumns().entrySet()) {
                String fieldName = entry.getKey();
                int colIndex = entry.getValue();
                if (colIndex < values.length) {
                    String rawValue = values[colIndex].trim();
                    if (!rawValue.isEmpty()) {
                        data.put(fieldName, rawValue);
                    }
                }
            }
        }

        return data;
    }

    private Object getCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }

        Object value = null;
        switch (cell.getCellType()) {
            case STRING:
                String stringValue = cell.getStringCellValue().trim();
                value = stringValue.isEmpty() ? null : stringValue;
                break;
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    value = cell.getLocalDateTimeCellValue();
                } else {
                    value = cell.getNumericCellValue();
                }
                break;
            case BOOLEAN:
                value = cell.getBooleanCellValue();
                break;
            case BLANK:
                value = null;
                break;
            default:
                String strValue = cell.toString().trim();
                value = strValue.isEmpty() ? null : strValue;
                break;
        }
        
        System.out.println("[CELL_VALUE] Cell type: " + cell.getCellType() + ", Value: " + value);
        return value;
    }

    private Escale validateAndBuildEscale(Map<String, Object> rowData, int lineNumber, ColumnMapping mapping, ImportResponse response, com.ommp.statistika.security.UserPrincipal principal)
            throws ImportValidationException {

        String rawPortValue = cleanText(rowData.get("PORT_NUM"));
        if (!isRowAllowedForCurrentUser(resolveRowPortCode(rowData), principal)) {
            throw new ImportValidationException(portAuthorizationErrorMessage(rawPortValue, principal));
        }

        Escale.EscaleBuilder builder = Escale.builder();

        // Optional business fields: keep import permissive even if these values are absent.
        String prCode = cleanText(rowData.get("PR_CODE"));
        if (prCode != null) {
            builder.prCode(prCode);
        }

        String prAn = cleanText(rowData.get("PR_AN"));
        if (prAn != null) {
            builder.prAn(prAn);
        }

        String portNum = cleanText(rowData.get("PORT_NUM"));
        if (portNum != null) {
            String resolvedPortCode = resolvePortCode(portNum);
            if (resolvedPortCode != null) {
                builder.portNum(resolvedPortCode);
                Port port = portRepository.findByCodePort(resolvedPortCode).orElse(null);
                if (port != null) {
                    builder.port(port);
                }
            } else {
                builder.portNum(portNum);
            }
        }

        // Dates: keep the value if it can be parsed, otherwise leave it null.
        try {
            LocalDate ddArrRade = parseDateValue(rowData.get("DD_ARR_RADE"));
            if (ddArrRade == null) {
                ddArrRade = parseDateValue(rowData.get("Date_Escale"));
            }
            if (ddArrRade == null) {
                ddArrRade = parseDateValue(rowData.get("DATE_ESCALE"));
            }
            if (ddArrRade != null) {
                builder.ddArrRade(ddArrRade);
            }
        } catch (DateTimeParseException e) {
            // Ignore and continue.
        }

        // Optional datetime fields
        try {
            if (rowData.containsKey("DDHH_ENTREE")) {
                LocalDateTime ddhhEntree = parseDateTimeValue(rowData.get("DDHH_ENTREE"));
                if (ddhhEntree != null) {
                    builder.ddhhEntree(ddhhEntree);
                }
            }
        } catch (DateTimeParseException e) {
            response.getAvertissements().add(
                String.format("Ligne %d : impossible de lire DDHH_ENTREE, valeur ignorée", lineNumber));
        }

        try {
            if (rowData.containsKey("DDHH_SORTIE")) {
                LocalDateTime ddhhSortie = parseDateTimeValue(rowData.get("DDHH_SORTIE"));
                if (ddhhSortie != null) {
                    builder.ddhhSortie(ddhhSortie);
                }
            }
        } catch (DateTimeParseException e) {
            response.getAvertissements().add(
                String.format("Ligne %d : impossible de lire DDHH_SORTIE, valeur ignorée", lineNumber));
        }

        try {
            if (rowData.containsKey("DDHH_ETD")) {
                LocalDateTime ddhhEtd = parseDateTimeValue(rowData.get("DDHH_ETD"));
                if (ddhhEtd != null) {
                    builder.ddhhEtd(ddhhEtd);
                }
            }
        } catch (DateTimeParseException e) {
            response.getAvertissements().add(
                String.format("Ligne %d : impossible de lire DDHH_ETD, valeur ignorée", lineNumber));
        }

        // Optional text fields
        String nomCapitaine = cleanText(rowData.get("NOM_CAPITAINE"));
        if (nomCapitaine != null) {
            builder.nomCapitaine(nomCapitaine);
        }

        String typescCode = normalizeText(rowData.get("TYPESC_CODE"));
        if (typescCode != null) {
            builder.typescCode(typescCode);
        }

        String numPasseport = cleanText(rowData.get("NUM_PASSEPORT"));
        if (numPasseport != null) {
            builder.numPasseport(numPasseport);
        } else {
            String fallbackNumPasse = cleanText(rowData.get("NUM_PASSE"));
            builder.numPasseport(fallbackNumPasse != null ? fallbackNumPasse : "");
        }

        String posteCode = cleanText(rowData.get("POSTE_CODE"));
        if (posteCode != null) {
            builder.posteCode(posteCode);
        }

        // Optional numeric fields: accept values as-is when they can be parsed; otherwise leave null.
        if (rowData.containsKey("CABS")) {
            try {
                Long cabs = parseLongValue(rowData.get("CABS"));
                builder.cabs(cabs);
            } catch (NumberFormatException e) {
                // Ignore and continue.
            }
        }
        if (rowData.containsKey("CABE")) {
            try {
                Long cabe = parseLongValue(rowData.get("CABE"));
                builder.cabe(cabe);
            } catch (NumberFormatException e) {
                // Ignore and continue.
            }
        }
        if (rowData.containsKey("TGR")) {
            try {
                Double tgr = parseDoubleValue(rowData.get("TGR"));
                builder.tgr(tgr);
            } catch (NumberFormatException e) {
                // Ignore and continue.
            }
        }
        if (rowData.containsKey("T_EAU_ARRIVEE")) {
            try {
                Double tEauArr = parseDoubleValue(rowData.get("T_EAU_ARRIVEE"));
                builder.tEauArrivee(tEauArr);
            } catch (NumberFormatException e) {
                // Ignore and continue.
            }
        }
        if (rowData.containsKey("T_EAU_SORTIE")) {
            try {
                Double tEauSor = parseDoubleValue(rowData.get("T_EAU_SORTIE"));
                builder.tEauSortie(tEauSor);
            } catch (NumberFormatException e) {
                // Ignore and continue.
            }
        }

        return builder.build();
    }

    private String resolveRowPortCode(Map<String, Object> rowData) {
        String rawPortValue = cleanText(rowData.get("PORT_NUM"));
        String resolvedPortCode = resolvePortCode(rawPortValue);
        return resolvedPortCode != null ? resolvedPortCode : rawPortValue;
    }

    private String portAuthorizationErrorMessage(String rawPortValue, com.ommp.statistika.security.UserPrincipal principal) {
        String assignedPortCode = resolvePortCodeForCurrentUser(principal);
        String resolvedAssignedPortCode = resolvePortCode(assignedPortCode);
        if (resolvedAssignedPortCode != null) {
            assignedPortCode = resolvedAssignedPortCode;
        }
        return "Le port du fichier « "
            + (rawPortValue != null ? rawPortValue : "(vide)")
            + " » ne correspond pas au port attribué à votre compte « "
            + (assignedPortCode != null ? assignedPortCode : "(aucun)")
            + " »";
    }

    private boolean isRowAllowedForCurrentUser(String rowPortCode, com.ommp.statistika.security.UserPrincipal principal) {
        if (principal == null) {
            return true;
        }

        boolean isAgentPort = principal.getAuthorities().stream()
            .anyMatch(authority -> "AGENT_PORT".equals(authority.getAuthority()));

        if (!isAgentPort) {
            return true;
        }

        String assignedPortCode = resolvePortCodeForCurrentUser(principal);
        if (assignedPortCode == null || assignedPortCode.isBlank()) {
            return false;
        }

        if (rowPortCode == null || rowPortCode.isBlank()) {
            return false;
        }

        String resolvedAssignedPortCode = resolvePortCode(assignedPortCode);
        if (resolvedAssignedPortCode != null) {
            assignedPortCode = resolvedAssignedPortCode;
        }

        String resolvedRowPortCode = resolvePortCode(rowPortCode);
        if (resolvedRowPortCode != null) {
            rowPortCode = resolvedRowPortCode;
        }

        return assignedPortCode.trim().equalsIgnoreCase(rowPortCode.trim());
    }

    private String resolvePortCode(String rawPortValue) {
        if (rawPortValue == null || rawPortValue.trim().isEmpty()) {
            return null;
        }

        String candidate = rawPortValue.trim();

        // Try exact port code first
        Port port = portRepository.findByCodePort(candidate).orElse(null);
        if (port != null) {
            return port.getCodePort();
        }

        // Try uppercase code and alternate lookups
        port = portRepository.findByCodePort(candidate.toUpperCase()).orElse(null);
        if (port != null) {
            return port.getCodePort();
        }

        port = portRepository.findByLocode(candidate).orElse(null);
        if (port != null) {
            return port.getCodePort();
        }

        port = portRepository.findByLocode(candidate.toUpperCase()).orElse(null);
        if (port != null) {
            return port.getCodePort();
        }

        port = portRepository.findByNomPortIgnoreCase(candidate).orElse(null);
        if (port != null) {
            return port.getCodePort();
        }

        String normalizedCandidate = normalizePortIdentifier(candidate);
        if (normalizedCandidate.isEmpty()) {
            return null;
        }

        Set<String> matchingPortCodes = new LinkedHashSet<>();
        for (Port knownPort : portRepository.findAll()) {
            if (knownPort.getCodePort() == null) {
                continue;
            }

            if (normalizedCandidate.equals(normalizePortIdentifier(knownPort.getCodePort()))
                    || normalizedCandidate.equals(normalizePortIdentifier(knownPort.getLocode()))
                    || normalizedCandidate.equals(normalizePortIdentifier(knownPort.getNomPort()))) {
                matchingPortCodes.add(knownPort.getCodePort());
            }
        }

        if (matchingPortCodes.size() == 1) {
            return matchingPortCodes.iterator().next();
        }

        return null;
    }

    private String normalizePortIdentifier(String value) {
        if (value == null) {
            return "";
        }

        return Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "")
            .replaceAll("[^A-Za-z0-9]", "")
            .toUpperCase(Locale.ROOT);
    }

    private boolean isRowEmpty(Row row) {
        for (int i = row.getFirstCellNum(); i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell == null) {
                continue;
            }
            if (cell.getCellType() == CellType.BLANK) {
                continue;
            }
            if (cell.getCellType() == CellType.STRING && cell.getStringCellValue().trim().isEmpty()) {
                continue;
            }
            return false;
        }
        return true;
    }

    @Override
    public com.ommp.statistika.dto.RapportImport importEscales(MultipartFile file, com.ommp.statistika.security.UserPrincipal principal) {
        // Legacy method - delegates to new implementation
        com.ommp.statistika.dto.RapportImport rapport = new com.ommp.statistika.dto.RapportImport();
        if (file == null || file.isEmpty()) {
            rapport.getErreurs().add(new ErreurLigne(0, "Aucun fichier fourni"));
            return rapport;
        }

        try {
            ImportResponse response = importFileWithPeriod(file, "01-01-2000", "31-12-2100", principal);
            rapport.setTotalLignes(response.getTotalLignes());
            rapport.setImportees(response.getImportees());
            rapport.setRejetees(response.getRejetees());
            rapport.setErreurs(response.getErreurs());
            rapport.setAnomalies(response.getAnomalies());
        } catch (Exception e) {
            rapport.getErreurs().add(new ErreurLigne(0, "Erreur : " + e.getMessage()));
        }

        return rapport;
    }

    private String detectSeparator(String line) {
        if (line == null || line.trim().isEmpty()) {
            return ";";
        }

        String[] candidates = {";", ",", "\t", "|"};
        int bestCount = -1;
        String bestSeparator = ";";

        for (String separator : candidates) {
            int count = countSeparatorOccurrences(line, separator);
            if (count > bestCount) {
                bestCount = count;
                bestSeparator = separator;
            }
        }

        return bestSeparator;
    }

    private int countSeparatorOccurrences(String line, String separator) {
        if (separator == null || separator.isEmpty() || line == null) {
            return 0;
        }

        int count = 0;
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == separator.charAt(0) && !inQuotes) {
                count++;
            }
        }

        return count;
    }

    private String[] splitCsvLine(String line) {
        return splitCsvLine(line, detectSeparator(line));
    }

    private String[] splitCsvLine(String line, String separator) {
        if (line == null) {
            return new String[0];
        }

        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (separator != null && separator.length() == 1 && ch == separator.charAt(0) && !inQuotes) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }

        values.add(current.toString());
        return values.toArray(new String[0]);
    }

    private ImportResponse importCsvFile(InputStream inputStream, String dateDebut, String dateFin, com.ommp.statistika.security.UserPrincipal principal) {
        ImportResponse response = new ImportResponse();
        ColumnMapping columnMapping = new ColumnMapping();
        Set<String> seenRows = new HashSet<>();
        Map<String, Integer> colonnesStatistiques = new HashMap<>();
        Map<String, List<Object>> colonnesValeurs = new HashMap<>();
        Map<String, List<Integer>> colonnesLignesManquantes = new HashMap<>();
        Map<String, Integer> valeursRemplaceesParColonne = new HashMap<>();
        int valeursManquantesRemplacees = 0;
        int doublonsElimines = 0;

        try (Scanner scanner = new Scanner(inputStream, "UTF-8")) {
            List<String> lines = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line != null && !line.trim().isEmpty()) {
                    lines.add(line);
                }
            }

            if (lines.isEmpty()) {
                response.getErreurs().add(new ErreurLigne(0, "Le fichier CSV est vide"));
                return response;
            }

            String separator = detectSeparator(lines.get(0));
            System.out.println("CSV separator detected: '" + separator + "'");
            System.out.println("Total lines in file: " + lines.size());
            
            List<String> headers = Arrays.asList(splitCsvLine(lines.get(0), separator));
            System.out.println("Headers detected: " + headers);
            System.out.println("Number of headers: " + headers.size());
            System.out.println("First header: " + (headers.isEmpty() ? "EMPTY" : headers.get(0)));
            
            columnMapping.detectColumns(headers);
            response.setMappingReport(columnMapping.getMappingReport());
            System.out.println("Column mapping report: " + columnMapping.getMappingReport());
            System.out.println("Detected columns count: " + columnMapping.getDetectedColumns().size());
            System.out.println("Detected columns: " + columnMapping.getDetectedColumns());
            
            // Use raw headers for statistics calculation if mapping fails
            boolean useRawHeaders = columnMapping.getDetectedColumns().isEmpty();
            System.out.println("Using raw headers for statistics: " + useRawHeaders);

            List<String> missingRequired = columnMapping.getMissingRequiredColumns();
            if (!missingRequired.isEmpty()) {
                String missingList = String.join(", ", missingRequired);
                response.getAvertissements().add("Colonnes manquantes : " + missingList + " (import permissif, validation ligne par ligne)");
            }

            List<String> missingOptional = columnMapping.getMissingOptionalColumns();
            if (!missingOptional.isEmpty()) {
                String missingList = String.join(", ", missingOptional);
                response.getAvertissements().add("Colonnes optionnelles non détectées : " + missingList);
            }

            List<Map<String, Object>> parsedRows = new ArrayList<>();
            List<Integer> parsedRowNumbers = new ArrayList<>();

            for (int rowIndex = 1; rowIndex < lines.size(); rowIndex++) {
                String[] values = splitCsvLine(lines.get(rowIndex), separator);
                if (values.length == 0 || Arrays.stream(values).allMatch(v -> v.trim().isEmpty())) {
                    continue;
                }

                response.setTotalLignes(response.getTotalLignes() + 1);

                Map<String, Object> rowData = null;
                try {
                    rowData = extractRowData(values, columnMapping, useRawHeaders, headers);
                    if (!isRowAllowedForCurrentUser(resolveRowPortCode(rowData), principal)) {
                        response.setRejetees(response.getRejetees() + 1);
                        String errorMsg = portAuthorizationErrorMessage(cleanText(rowData.get("PORT_NUM")), principal);
                        response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                        addDetailedError(response, rowIndex + 1, errorMsg, rowData, "PORT_NUM",
                                rowData.get("PORT_NUM"), "PORT_NOT_AUTHORIZED");
                        continue;
                    }

                    parsedRows.add(rowData);
                    parsedRowNumbers.add(rowIndex);

                    // Collect per-column values for type detection
                    mettreAJourStatistiquesColonnes(rowData, columnMapping, colonnesStatistiques, rowIndex, colonnesValeurs, colonnesLignesManquantes, useRawHeaders, headers);
                } catch (Exception ex) {
                    response.setRejetees(response.getRejetees() + 1);
                    String errorMsg = "Erreur lors du traitement : " + ex.getClass().getSimpleName() + " - " + ex.getMessage();
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                    System.err.println("Line " + (rowIndex + 1) + " rejected (exception): " + errorMsg + " | Row data: " + rowData);
                    ex.printStackTrace();
                }
            }

            // Calculate column types before imputation
            Map<String, String> columnTypes = new java.util.HashMap<>();
            for (Map.Entry<String, List<Object>> entry : colonnesValeurs.entrySet()) {
                String columnName = entry.getKey();
                List<Object> values = entry.getValue();
                String columnType = determinerTypeDonnees(columnName, values);
                columnTypes.put(columnName, columnType);
            }

            // Perform imputation and import with the computed column types
            for (int i = 0; i < parsedRows.size(); i++) {
                Map<String, Object> rowData = parsedRows.get(i);
                int rowIndex = parsedRowNumbers.get(i);

                try {
                    int valeursRemplaceesLigne = nettoyerDonneesManquantes(rowData, columnMapping, colonnesValeurs,
                            columnTypes, headers, valeursRemplaceesParColonne);
                    valeursManquantesRemplacees += valeursRemplaceesLigne;

                    String rowKey = com.ommp.statistika.service.impl.DataCleaner.generateRowKey(rowData);
                    
                    // Check for duplicates within current batch (optimization)
                    if (rowKey != null) {
                        if (seenRows.contains(rowKey)) {
                            doublonsElimines++;
                            response.setRejetees(response.getRejetees() + 1);
                            String errorMsg = "Doublon détecté : cette escale a déjà été importée (même fichier)";
                            response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                            addDetailedError(response, rowIndex + 1, errorMsg, rowData, null, null, "DUPLICATE_BATCH");
                            System.err.println("Line " + (rowIndex + 1) + " rejected: " + errorMsg + " | Row data: " + rowData);
                            continue;
                        }
                        seenRows.add(rowKey);
                    } else {
                        System.out.println("[DUPLICATE_CHECK] Row " + (rowIndex + 1) + " has no business key, skipping duplicate detection.");
                    }

                    // Check for duplicates in database - DISABLED for testing
                    String prCode = cleanText(rowData.get("PR_CODE"));
                    String prAn = cleanText(rowData.get("PR_AN"));
                    String portNum = cleanText(rowData.get("PORT_NUM"));
                    LocalDate ddArrRade = null;
                    try {
                        ddArrRade = parseDateValue(rowData.get("DD_ARR_RADE"));
                    } catch (Exception e) {
                        // Date parsing will be handled in validateAndBuildEscale
                    }
                    
                    if (prCode != null && prAn != null && portNum != null && ddArrRade != null) {
                        boolean existsInDb = escaleRepository.existsByBusinessKey(prCode, prAn, portNum, ddArrRade);
                        if (existsInDb) {
                            doublonsElimines++;
                            response.setRejetees(response.getRejetees() + 1);
                            String errorMsg = "Doublon détecté : cette escale existe déjà dans la base de données";
                            response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                            System.err.println("Line " + (rowIndex + 1) + " rejected: " + errorMsg + " | Row data: " + rowData);
                            continue;
                        }
                    }

                    Escale escale = validateAndBuildEscale(rowData, rowIndex + 1, columnMapping, response, principal);
                    System.out.println("Line " + (rowIndex + 1) + " validated successfully | DD_ARR_RADE: " + escale.getDdArrRade());

                    // Check if within date range - DISABLED for now to allow all imports
                    // if (escale.getDdArrRade() != null) {
                    //     if (escale.getDdArrRade().isBefore(startDate) || escale.getDdArrRade().isAfter(endDate)) {
                    //         response.setRejetees(response.getRejetees() + 1);
                    //         String errorMsg = "L'escale n'est pas dans la période spécifiée (" + dateDebut + " - " + dateFin + ") | Date: " + escale.getDdArrRade();
                    //         response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                    //         System.err.println("Line " + (rowIndex + 1) + " rejected: " + errorMsg);
                    //         continue;
                    //     }
                    // }

                    escaleRepository.save(escale);
                    response.setImportees(response.getImportees() + 1);
                } catch (ImportValidationException ex) {
                    response.setRejetees(response.getRejetees() + 1);
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, ex.getMessage()));
                    System.err.println("Line " + (rowIndex + 1) + " rejected (validation): " + ex.getMessage() + " | Row data: " + rowData);
                } catch (Exception ex) {
                    response.setRejetees(response.getRejetees() + 1);
                    String errorMsg = "Erreur lors du traitement : " + ex.getClass().getSimpleName() + " - " + ex.getMessage();
                    response.getErreurs().add(new ErreurLigne(rowIndex + 1, errorMsg));
                    System.err.println("Line " + (rowIndex + 1) + " rejected (exception): " + errorMsg + " | Row data: " + rowData);
                    ex.printStackTrace();
                }
            }

            // Générer les KPI statistiques
            KpiStatistiques kpi = genererKpiStatistiques(response, colonnesStatistiques, valeursManquantesRemplacees,
                    valeursRemplaceesParColonne, parsedRows.size(), doublonsElimines, colonnesValeurs,
                    colonnesLignesManquantes);
            response.setKpiStatistiques(kpi);

        } catch (Exception ex) {
            response.getErreurs().add(new ErreurLigne(0, "Erreur de lecture du fichier CSV : " + ex.getClass().getSimpleName() + " - " + ex.getMessage()));
            System.err.println("Erreur CSV: " + ex.getMessage());
            ex.printStackTrace();
        }

        return response;
    }

    private int nettoyerDonneesManquantes(Map<String, Object> rowData, ColumnMapping columnMapping,
            Map<String, List<Object>> colonnesValeurs, Map<String, String> columnTypes, List<String> headers,
            Map<String, Integer> valeursRemplaceesParColonne) {
        int valeursRemplacees = 0;

        Set<String> expectedFields = new LinkedHashSet<>();
        if (headers != null && !headers.isEmpty()) {
            if (columnMapping != null && !columnMapping.getDetectedColumns().isEmpty()) {
                expectedFields.addAll(columnMapping.getDetectedColumns().keySet());
            } else {
                expectedFields.addAll(headers);
            }
        }
        if (rowData != null) {
            expectedFields.addAll(rowData.keySet());
        }

        for (String fieldName : expectedFields) {
            Object currentValue = rowData != null ? rowData.get(fieldName) : null;
            boolean isMissing = !rowData.containsKey(fieldName) || currentValue == null || currentValue.toString().trim().isEmpty();
            if (!isMissing) {
                String columnType = columnTypes.getOrDefault(fieldName, "Texte");
                if (columnType.equals("Date/Heure") && currentValue != null) {
                    String rawValue = currentValue.toString().trim();
                    if (!isDateValue(rawValue)) {
                        rowData.put(fieldName, null);
                    }
                }
                continue;
            }

            String columnType = columnTypes.getOrDefault(fieldName, "Texte");
            List<Object> columnValues = colonnesValeurs.get(fieldName);

            if (columnType.equals("Numérique")) {
                if ("CABS".equalsIgnoreCase(fieldName) || "CABE".equalsIgnoreCase(fieldName)) {
                    rowData.put(fieldName, 0L);
                    valeursRemplacees++;
                    valeursRemplaceesParColonne.merge(fieldName, 1, Integer::sum);
                } else {
                    rowData.put(fieldName, 0.0);
                    valeursRemplacees++;
                    valeursRemplaceesParColonne.merge(fieldName, 1, Integer::sum);
                }
            } else if (columnType.equals("Texte") && columnValues != null && !columnValues.isEmpty()) {
                String mode = calculateMode(columnValues);
                if (mode != null) {
                    rowData.put(fieldName, mode);
                    valeursRemplacees++;
                    valeursRemplaceesParColonne.merge(fieldName, 1, Integer::sum);
                }
            } else if (columnType.equals("Date/Heure")) {
                rowData.put(fieldName, null);
            } else {
                rowData.put(fieldName, "");
            }
        }

        return valeursRemplacees;
    }
    
    private Double calculateMedian(List<Object> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        
        List<Double> numericValues = new java.util.ArrayList<>();
        for (Object val : values) {
            if (val != null && !val.toString().trim().isEmpty()) {
                try {
                    numericValues.add(Double.parseDouble(val.toString().replace(',', '.')));
                } catch (NumberFormatException e) {
                    // Skip non-numeric values
                }
            }
        }
        
        if (numericValues.isEmpty()) {
            return null;
        }
        
        java.util.Collections.sort(numericValues);
        int size = numericValues.size();
        if (size % 2 == 0) {
            return (numericValues.get(size / 2 - 1) + numericValues.get(size / 2)) / 2.0;
        } else {
            return numericValues.get(size / 2);
        }
    }
    
    private String calculateMode(List<Object> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        
        Map<String, Integer> frequencyMap = new java.util.HashMap<>();
        for (Object val : values) {
            if (val != null && !val.toString().trim().isEmpty()) {
                String strVal = val.toString();
                frequencyMap.put(strVal, frequencyMap.getOrDefault(strVal, 0) + 1);
            }
        }
        
        if (frequencyMap.isEmpty()) {
            return null;
        }
        
        String mode = null;
        int maxCount = 0;
        for (Map.Entry<String, Integer> entry : frequencyMap.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mode = entry.getKey();
            }
        }
        
        return mode;
    }

    private String resolvePortCodeForCurrentUser(com.ommp.statistika.security.UserPrincipal principal) {
        if (principal == null) {
            return null;
        }

        // Check user role
        boolean isAgentPort = principal.getAuthorities().stream()
            .anyMatch(authority -> "AGENT_PORT".equals(authority.getAuthority()));
        boolean isAdmin = principal.getAuthorities().stream()
            .anyMatch(authority -> "ADMIN_DED".equals(authority.getAuthority()) || "SUPER_ADMIN".equals(authority.getAuthority()));

        // ADMIN_DED and SUPER_ADMIN see all data (no port filter)
        if (isAdmin) {
            return null;
        }

        // AGENT_PORT must have a port assigned
        if (!isAgentPort) {
            return null;
        }

        // Try to get port code from principal first
        String principalPortCode = principal.getPortCode();
        if (principalPortCode != null && !principalPortCode.isBlank()) {
            return principalPortCode;
        }

        // Fallback: fetch from database with port loaded (use port code)
        if (principal.getId() != null) {
            return utilisateurRepository.findByIdWithPort(principal.getId())
                .map(com.ommp.statistika.entity.Utilisateur::getPortCode)
                .orElse(null);
        }
        if (principal.getEmail() != null) {
            return utilisateurRepository.findByEmailWithPort(principal.getEmail())
                .map(com.ommp.statistika.entity.Utilisateur::getPortCode)
                .orElse(null);
        }

        return null;
    }

    private void mettreAJourStatistiquesColonnes(Map<String, Object> rowData, ColumnMapping columnMapping, 
            Map<String, Integer> colonnesStatistiques, int rowIndex, Map<String, List<Object>> colonnesValeurs, 
            Map<String, List<Integer>> colonnesLignesManquantes, boolean useRawHeaders, List<String> headers) {
        
        if (useRawHeaders) {
            // Use raw headers for statistics when mapping fails
            for (int i = 0; i < headers.size(); i++) {
                String headerName = headers.get(i);
                colonnesStatistiques.put(headerName, colonnesStatistiques.getOrDefault(headerName, 0) + 1);
                
                // Collecter les valeurs pour calculer les statistiques
                if (i < rowData.size() && rowData.containsKey(headerName) && rowData.get(headerName) != null && 
                    !rowData.get(headerName).toString().trim().isEmpty()) {
                    colonnesValeurs.computeIfAbsent(headerName, k -> new ArrayList<>()).add(rowData.get(headerName));
                } else {
                    // Compter les valeurs manquantes et enregistrer les numéros de lignes
                    String missingKey = headerName + "_missing";
                    colonnesStatistiques.put(missingKey, colonnesStatistiques.getOrDefault(missingKey, 0) + 1);
                    colonnesLignesManquantes.computeIfAbsent(headerName, k -> new ArrayList<>()).add(rowIndex + 1);
                }
            }
        } else {
            // Use mapped columns for statistics
            for (Map.Entry<String, Integer> entry : columnMapping.getDetectedColumns().entrySet()) {
                String fieldName = entry.getKey();
                colonnesStatistiques.put(fieldName, colonnesStatistiques.getOrDefault(fieldName, 0) + 1);
                
                // Collecter les valeurs pour calculer les statistiques
                if (fieldName.equals("PORT_NUM")) {
                    System.out.println("[STATS_COLLECTION] Processing PORT_NUM - containsKey: " + rowData.containsKey(fieldName) + 
                                       ", value: " + rowData.get(fieldName) + 
                                       ", isNull: " + (rowData.get(fieldName) == null) +
                                       ", isEmpty: " + (rowData.get(fieldName) != null && rowData.get(fieldName).toString().trim().isEmpty()));
                }
                
                if (rowData.containsKey(fieldName) && rowData.get(fieldName) != null && 
                    !rowData.get(fieldName).toString().trim().isEmpty()) {
                    colonnesValeurs.computeIfAbsent(fieldName, k -> new ArrayList<>()).add(rowData.get(fieldName));
                    if (fieldName.equals("PORT_NUM")) {
                        System.out.println("[STATS_COLLECTION] PORT_NUM value added to statistics: " + rowData.get(fieldName));
                    }
                } else {
                    // Compter les valeurs manquantes et enregistrer les numéros de lignes
                    String missingKey = fieldName + "_missing";
                    colonnesStatistiques.put(missingKey, colonnesStatistiques.getOrDefault(missingKey, 0) + 1);
                    colonnesLignesManquantes.computeIfAbsent(fieldName, k -> new ArrayList<>()).add(rowIndex + 1);
                    if (fieldName.equals("PORT_NUM")) {
                        System.out.println("[STATS_COLLECTION] PORT_NUM counted as missing at line " + (rowIndex + 1));
                    }
                }
            }
        }
    }

    private KpiStatistiques genererKpiStatistiques(ImportResponse response,
            Map<String, Integer> colonnesStatistiques, int valeursManquantesRemplacees,
            Map<String, Integer> valeursRemplaceesParColonne, int lignesDansPerimetre, int doublonsElimines,
            Map<String, List<Object>> colonnesValeurs,
            Map<String, List<Integer>> colonnesLignesManquantes) {
        
        int totalLignes = response.getTotalLignes();
        int lignesImportees = response.getImportees();
        
        // Calculate total missing values across all columns
        int totalValeursManquantes = 0;
        int totalValeursGlobal = 0;
        for (Map.Entry<String, Integer> entry : colonnesStatistiques.entrySet()) {
            if (!entry.getKey().endsWith("_missing")) {
                int valeursManquantes = colonnesStatistiques.getOrDefault(entry.getKey() + "_missing", 0);
                totalValeursGlobal += entry.getValue();
                totalValeursManquantes += valeursManquantes;
            }
        }
        
        double tauxNettoyage = totalValeursGlobal > 0
                ? (double) valeursManquantesRemplacees / totalValeursGlobal * 100
                : 0;
        double tauxReussite = totalLignes > 0 ? (double) lignesImportees / totalLignes * 100 : 0;
        double tauxDoublons = lignesDansPerimetre > 0
                ? (double) doublonsElimines / lignesDansPerimetre * 100
                : 0;
        double tauxValeursManquantes = totalValeursGlobal > 0 ? (double) totalValeursManquantes / totalValeursGlobal * 100 : 0;
        
        // Calculate completeness rate (percentage of non-empty cells)
        double completenessRate = totalValeursGlobal > 0 ? 
            (double) (totalValeursGlobal - totalValeursManquantes) / totalValeursGlobal * 100 : 0;
        
        // Calculate quality score (weighted: completeness 50%, coherence 30%, uniqueness 20%)
        double uniqueness = lignesDansPerimetre > 0
                ? (double) (lignesDansPerimetre - doublonsElimines) / lignesDansPerimetre * 100
                : 100;
        double coherence = completenessRate * 0.95; // Slightly reduced for potential format issues
        double qualityScore = completenessRate * 0.5 + coherence * 0.3 + uniqueness * 0.2;
        
        Map<String, KpiStatistiques.StatistiquesColonne> statsColonnes = new HashMap<>();
        
        for (Map.Entry<String, Integer> entry : colonnesStatistiques.entrySet()) {
            String key = entry.getKey();
            if (!key.endsWith("_missing")) {
                String nomColonne = key;
                int valeursManquantes = colonnesStatistiques.getOrDefault(key + "_missing", 0);
                int totalValeurs = entry.getValue();
                int valeursRemplacees = Math.min(valeursManquantes,
                        valeursRemplaceesParColonne.getOrDefault(nomColonne, 0));
                double tauxRemplissage = totalValeurs > 0 ? 
                    (double) (totalValeurs - valeursManquantes) / totalValeurs * 100 : 0;
                
                // Calculer les nouvelles statistiques
                String valeurDominante = null;
                String valeurMoinsFrequente = null;
                Double moyenne = null;
                Double ecartType = null;
                
                List<Object> valeurs = colonnesValeurs.getOrDefault(nomColonne, new ArrayList<>());
                String typeDonnees = determinerTypeDonnees(nomColonne, valeurs);
                if (!valeurs.isEmpty()) {
                    // Calculer la valeur dominante (mode) et la valeur la moins fréquente
                    Map<String, Long> frequencies = new HashMap<>();
                    for (Object val : valeurs) {
                        String strVal = String.valueOf(val);
                        frequencies.put(strVal, frequencies.getOrDefault(strVal, 0L) + 1);
                    }
                    
                    valeurDominante = frequencies.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey)
                        .orElse(null);
                    
                    valeurMoinsFrequente = frequencies.entrySet().stream()
                        .min(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey)
                        .orElse(null);
                    
                    // Calculer moyenne et écart type pour colonnes numériques
                    if (typeDonnees.equals("Numérique")) {
                        List<Double> numericValues = valeurs.stream()
                            .map(v -> parseDoubleValue(v))
                            .filter(Objects::nonNull)
                            .collect(java.util.stream.Collectors.toList());
                        
                        if (!numericValues.isEmpty()) {
                            final double calculatedMoyenne = numericValues.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                            moyenne = calculatedMoyenne;
                            double variance = numericValues.stream()
                                .mapToDouble(v -> Math.pow(v - calculatedMoyenne, 2))
                                .average().orElse(0);
                            ecartType = Math.sqrt(variance);
                        }
                    }
                }
                
                // Detect outliers using IQR method for numeric columns
                List<String> outliers = new ArrayList<>();
                if (typeDonnees.equals("Numérique") && !valeurs.isEmpty()) {
                    List<Double> numericValues = valeurs.stream()
                        .map(v -> parseDoubleValue(v))
                        .filter(Objects::nonNull)
                        .sorted()
                        .collect(java.util.stream.Collectors.toList());
                    
                    if (numericValues.size() >= 4) {
                        int q1Index = numericValues.size() / 4;
                        int q3Index = (numericValues.size() * 3) / 4;
                        double q1 = numericValues.get(q1Index);
                        double q3 = numericValues.get(q3Index);
                        double iqr = q3 - q1;
                        double lowerBound = q1 - 1.5 * iqr;
                        double upperBound = q3 + 1.5 * iqr;
                        
                        for (Double val : numericValues) {
                            if (val < lowerBound || val > upperBound) {
                                outliers.add(String.valueOf(val));
                            }
                        }
                    }
                }
                
                statsColonnes.put(nomColonne, KpiStatistiques.StatistiquesColonne.builder()
                    .nomColonne(nomColonne)
                    .totalValeurs(totalValeurs)
                    .valeursManquantes(valeursManquantes)
                    .valeursRemplacees(valeursRemplacees)
                    .tauxRemplissage(tauxRemplissage)
                    .typeDonnees(typeDonnees)
                    .valeurDominante(valeurDominante)
                    .valeurMoinsFrequente(valeurMoinsFrequente)
                    .moyenne(moyenne)
                    .ecartType(ecartType)
                    .lignesAvecValeursManquantes(colonnesLignesManquantes.getOrDefault(nomColonne, new ArrayList<>()))
                    .outliers(outliers)
                    .build());
            }
        }
        
        String resumeNettoyage = String.format(
            "Nettoyage effectué : %d lignes traitées, %d doublons éliminés, %d valeurs manquantes remplacées. " +
            "Taux de nettoyage : %.1f%%, Taux de réussite : %.1f%%",
            lignesDansPerimetre, doublonsElimines, valeursManquantesRemplacees, tauxNettoyage, tauxReussite
        );
        
        return KpiStatistiques.builder()
            .totalLignes(totalLignes)
            .lignesNettoyees(lignesDansPerimetre)
            .lignesImportees(lignesImportees)
            .doublonsElimines(doublonsElimines)
            .valeursManquantesRemplacees(valeursManquantesRemplacees)
            .totalValeursManquantes(totalValeursManquantes)
            .tauxNettoyage(tauxNettoyage)
            .tauxReussite(tauxReussite)
            .tauxDoublons(tauxDoublons)
            .completenessRate(completenessRate)
            .qualityScore(qualityScore)
            .statistiquesColonnes(statsColonnes)
            .resumeNettoyage(resumeNettoyage)
            .build();
    }

    private String determinerTypeDonnees(String nomColonne, List<Object> valeurs) {
        if (valeurs == null || valeurs.isEmpty()) {
            return "Texte";
        }

        int numericCount = 0;
        int dateCount = 0;
        int totalCount = 0;
        final double majorityThreshold = 0.95;

        for (Object val : valeurs) {
            if (val == null) {
                continue;
            }

            String strVal = val.toString().trim();
            if (strVal.isEmpty()) {
                continue;
            }

            if ("Date_Escale".equalsIgnoreCase(nomColonne)) {
                System.out.println("[DATE_DEBUG] Date_Escale raw value='" + strVal + "' type=" + val.getClass().getSimpleName());
            }

            totalCount++;

            boolean isNumeric = false;
            try {
                Double.parseDouble(strVal.replace(',', '.'));
                isNumeric = true;
            } catch (NumberFormatException e) {
                // Not numeric
            }

            if (isNumeric) {
                numericCount++;
            }

            if (isDateValue(strVal)) {
                dateCount++;
            }
        }

        if (totalCount == 0) {
            return "Texte";
        }

        double numericRatio = (double) numericCount / totalCount;
        double dateRatio = (double) dateCount / totalCount;

        if (numericRatio >= majorityThreshold) {
            return "Numérique";
        } else if (dateRatio >= majorityThreshold) {
            return "Date/Heure";
        } else {
            return "Texte";
        }
    }
    
    private boolean isDateValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        String trimmedValue = value.trim();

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
                java.time.LocalDate.parse(trimmedValue, formatter);
                return true;
            } catch (Exception ignored) {
                // Try next format
            }
        }

        try {
            java.time.format.DateTimeFormatter isoDateFormatter =
                java.time.format.DateTimeFormatter.ISO_LOCAL_DATE
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);
            java.time.LocalDate.parse(trimmedValue, isoDateFormatter);
            return true;
        } catch (Exception ignored) {
            // Try ISO date-time format as well
        }

        try {
            java.time.format.DateTimeFormatter isoDateTimeFormatter =
                java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);
            java.time.LocalDateTime.parse(trimmedValue, isoDateTimeFormatter);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    // Utility methods to replace DataCleaner calls
    private String cleanText(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? null : text;
    }

    private String normalizeText(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim().toUpperCase();
        return text.isEmpty() ? null : text;
    }

    private LocalDate parseInputDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        String text = value.trim();
        String[] formats = {
            "dd/MM/yyyy", "dd-MM-yyyy", "dd.MM.yyyy",
            "yyyy-MM-dd", "yyyy/MM/dd", "yyyy.MM.dd",
            "dd/MM/yy", "dd-MM-yy", "dd.MM.yy"
        };

        for (String format : formats) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
                return LocalDate.parse(text, formatter);
            } catch (Exception ignored) {
                // Try next format
            }
        }

        try {
            return LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception e) {
            System.err.println("Invalid date detected: " + text + " - " + e.getMessage());
            throw e;
        }
    }

    private LocalDate parseDateValue(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return null;
        }
        // Delegate to DataCleaner which handles LocalDate/LocalDateTime/Excel numeric and many formats
        try {
            return com.ommp.statistika.service.impl.DataCleaner.parseDate(value);
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDateTime parseDateTimeValue(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return null;
        }
        // Delegate to DataCleaner which handles LocalDate/LocalDateTime/Excel numeric and many formats
        try {
            return com.ommp.statistika.service.impl.DataCleaner.parseDateTime(value);
        } catch (Exception e) {
            return null;
        }
    }

    private Long parseLongValue(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return null;
        }
        return Long.parseLong(text.replace(",", ""));
    }

    private Double parseDoubleValue(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return null;
        }
        return Double.parseDouble(text.replace(",", "."));
    }
}


