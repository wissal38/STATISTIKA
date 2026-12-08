package com.ommp.statistika.service.impl;

import com.ommp.statistika.dto.ImportResponse;
import com.ommp.statistika.dto.KpiStatistiques;
import com.ommp.statistika.entity.Escale;
import com.ommp.statistika.entity.Port;
import com.ommp.statistika.entity.Utilisateur;
import com.ommp.statistika.repository.EscaleRepository;
import com.ommp.statistika.repository.PortRepository;
import com.ommp.statistika.repository.UtilisateurRepository;
import com.ommp.statistika.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DataImportServiceImplPortAccessTest {

    @Test
    void acceptsAccentedPortNameForAgentAssignedToThatPort() throws Exception {
        PortRepository portRepository = mock(PortRepository.class);
        when(portRepository.findByCodePort("Rades")).thenReturn(Optional.empty());
        when(portRepository.findByCodePort("RADES")).thenReturn(Optional.empty());
        when(portRepository.findByLocode("Rades")).thenReturn(Optional.empty());
        when(portRepository.findByLocode("RADES")).thenReturn(Optional.empty());
        when(portRepository.findByNomPortIgnoreCase("Rades")).thenReturn(Optional.empty());
        when(portRepository.findAll()).thenReturn(List.of(
            Port.builder().codePort("RD").nomPort("Radès").locode("TNRDS").build()
        ));

        DataImportServiceImpl service = new DataImportServiceImpl(
            mock(EscaleRepository.class),
            portRepository,
            mock(UtilisateurRepository.class)
        );

        String resolvedCode = (String) invoke(service, "resolvePortCode", new Class<?>[] { String.class }, "Rades");
        UserPrincipal principal = new UserPrincipal(
            1L,
            "agent@example.test",
            "",
            "RD",
            List.of(new SimpleGrantedAuthority("AGENT_PORT"))
        );
        boolean allowed = (boolean) invoke(
            service,
            "isRowAllowedForCurrentUser",
            new Class<?>[] { String.class, UserPrincipal.class },
            resolvedCode,
            principal
        );

        assertEquals("RD", resolvedCode);
        assertTrue(allowed);
    }

    @Test
    void doesNotResolveAmbiguousNormalizedPortNames() throws Exception {
        PortRepository portRepository = mock(PortRepository.class);
        when(portRepository.findByCodePort("Rades")).thenReturn(Optional.empty());
        when(portRepository.findByCodePort("RADES")).thenReturn(Optional.empty());
        when(portRepository.findByLocode("Rades")).thenReturn(Optional.empty());
        when(portRepository.findByLocode("RADES")).thenReturn(Optional.empty());
        when(portRepository.findByNomPortIgnoreCase("Rades")).thenReturn(Optional.empty());
        when(portRepository.findAll()).thenReturn(List.of(
            Port.builder().codePort("RD").nomPort("Radès").build(),
            Port.builder().codePort("RDX").nomPort("Rades").build()
        ));

        DataImportServiceImpl service = new DataImportServiceImpl(
            mock(EscaleRepository.class),
            portRepository,
            mock(UtilisateurRepository.class)
        );

        String resolvedCode = (String) invoke(service, "resolvePortCode", new Class<?>[] { String.class }, "Rades");

        assertNull(resolvedCode);
    }

    @Test
    void excludesUnauthorizedRowsFromCleaningAndColumnStatistics() {
        PortRepository portRepository = mock(PortRepository.class);
        Port rades = Port.builder().codePort("RD").nomPort("Radès").locode("TNRDS").build();
        Port goulette = Port.builder().codePort("LG").nomPort("La Goulette").locode("TNLGN").build();
        when(portRepository.findByCodePort("RD")).thenReturn(Optional.of(rades));
        when(portRepository.findByCodePort("LG")).thenReturn(Optional.of(goulette));

        EscaleRepository escaleRepository = mock(EscaleRepository.class);
        when(escaleRepository.existsByBusinessKey(anyString(), anyString(), anyString(), any(LocalDate.class)))
                .thenReturn(false);

        DataImportServiceImpl service = new DataImportServiceImpl(
            escaleRepository,
            portRepository,
            mock(UtilisateurRepository.class)
        );
        UserPrincipal principal = new UserPrincipal(
            1L,
            "agent@example.test",
            "",
            "RD",
            List.of(new SimpleGrantedAuthority("AGENT_PORT"))
        );
        String csv = "PORT_NUM;PR_CODE;PR_AN;DD_ARR_RADE\n"
                + "RD;ALLOWED;2026;2026-01-01\n"
                + "LG;OTHER;;2026-01-02\n";
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "escales.csv",
            "text/csv",
            csv.getBytes(StandardCharsets.UTF_8)
        );

        ImportResponse response = service.importFileWithPeriod(file, "2026-01-01", "2026-12-31", principal);

        assertEquals(2, response.getTotalLignes());
        assertEquals(1, response.getImportees());
        assertEquals(1, response.getRejetees());

        KpiStatistiques statistics = response.getKpiStatistiques();
        assertEquals(1, statistics.getLignesNettoyees());
        assertEquals(0, statistics.getValeursManquantesRemplacees());
        assertEquals(0, statistics.getDoublonsElimines());
        assertEquals(1, statistics.getStatistiquesColonnes().get("PR_CODE").getTotalValeurs());
        assertEquals("ALLOWED", statistics.getStatistiquesColonnes().get("PR_CODE").getValeurDominante());
    }

    @Test
    void importsRowsWhenAssignedPortIsLoadedFromUserRecord() throws Exception {
        Port rades = Port.builder().codePort("RD").nomPort("Radès").locode("TNRDS").build();
        PortRepository portRepository = mock(PortRepository.class);
        when(portRepository.findByCodePort("RD")).thenReturn(Optional.of(rades));
        when(portRepository.findAll()).thenReturn(List.of(rades));

        Utilisateur utilisateur = Utilisateur.builder()
                .id(1L)
                .email("agent@example.test")
                .port(rades)
                .build();
        UtilisateurRepository utilisateurRepository = mock(UtilisateurRepository.class);
        when(utilisateurRepository.findByIdWithPort(1L)).thenReturn(Optional.of(utilisateur));

        EscaleRepository escaleRepository = mock(EscaleRepository.class);
        when(escaleRepository.existsByBusinessKey(anyString(), anyString(), anyString(), any(LocalDate.class)))
                .thenReturn(false);
        when(escaleRepository.save(any(Escale.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DataImportServiceImpl service = new DataImportServiceImpl(
            escaleRepository,
            portRepository,
            utilisateurRepository
        );
        UserPrincipal principal = new UserPrincipal(
            1L,
            "agent@example.test",
            "",
            null,
            List.of(new SimpleGrantedAuthority("AGENT_PORT"))
        );
        byte[] workbookBytes;
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Escales");
            var header = sheet.createRow(0);
            header.createCell(0).setCellValue("PORT_NUM");
            header.createCell(1).setCellValue("PR_CODE");
            header.createCell(2).setCellValue("PR_AN");
            header.createCell(3).setCellValue("DD_ARR_RADE");

            for (int i = 1; i <= 15; i++) {
                var row = sheet.createRow(i);
                row.createCell(0).setCellValue("Radès");
                row.createCell(1).setCellValue("RADES-" + i);
                row.createCell(2).setCellValue("2026");
                row.createCell(3).setCellValue(LocalDate.of(2026, 1, i).toString());
            }

            workbook.write(output);
            workbookBytes = output.toByteArray();
        }
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "Statistika_Rades_2026.xlsx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            workbookBytes
        );

        ImportResponse response = service.importFileWithPeriod(file, "2026-01-01", "2026-12-31", principal);

        assertEquals(15, response.getTotalLignes());
        assertEquals(15, response.getImportees());
        assertEquals(0, response.getRejetees());
        var savedEscale = forClass(Escale.class);
        verify(escaleRepository, times(15)).save(savedEscale.capture());
        assertEquals(15, savedEscale.getAllValues().size());
        assertTrue(savedEscale.getAllValues().stream().allMatch(escale ->
                escale.getPort() != null && "RD".equals(escale.getPortNum())));
    }

    @Test
    void calculatesMissingValuesAndReplacementsPerColumn() {
        Port rades = Port.builder().codePort("RD").nomPort("Radès").locode("TNRDS").build();
        PortRepository portRepository = mock(PortRepository.class);
        when(portRepository.findByCodePort("RD")).thenReturn(Optional.of(rades));

        EscaleRepository escaleRepository = mock(EscaleRepository.class);
        when(escaleRepository.existsByBusinessKey(anyString(), anyString(), anyString(), any(LocalDate.class)))
                .thenReturn(false);
        when(escaleRepository.save(any(Escale.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DataImportServiceImpl service = new DataImportServiceImpl(
            escaleRepository,
            portRepository,
            mock(UtilisateurRepository.class)
        );
        UserPrincipal principal = new UserPrincipal(
            1L,
            "agent@example.test",
            "",
            "RD",
            List.of(new SimpleGrantedAuthority("AGENT_PORT"))
        );
        String csv = "PORT_NUM;PR_CODE;PR_AN;DD_ARR_RADE\n"
                + "RD;A;2026;2026-01-01\n"
                + "RD;;2026;2026-01-02\n";
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "escales.csv",
            "text/csv",
            csv.getBytes(StandardCharsets.UTF_8)
        );

        ImportResponse response = service.importFileWithPeriod(file, "2026-01-01", "2026-12-31", principal);

        assertEquals(2, response.getImportees());
        KpiStatistiques statistics = response.getKpiStatistiques();
        KpiStatistiques.StatistiquesColonne prCode = statistics.getStatistiquesColonnes().get("PR_CODE");
        assertEquals(2, prCode.getTotalValeurs());
        assertEquals(1, prCode.getValeursManquantes());
        assertEquals(1, prCode.getValeursRemplacees());
        assertEquals(50.0, prCode.getTauxRemplissage());
        assertEquals(1, statistics.getTotalValeursManquantes());
        assertEquals(87.5, statistics.getCompletenessRate());
    }

    private Object invoke(DataImportServiceImpl service, String methodName, Class<?>[] parameterTypes, Object... args)
            throws Exception {
        Method method = DataImportServiceImpl.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        return method.invoke(service, args);
    }
}
