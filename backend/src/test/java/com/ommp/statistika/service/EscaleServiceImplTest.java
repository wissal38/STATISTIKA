package com.ommp.statistika.service;

import com.ommp.statistika.dto.EscaleRequest;
import com.ommp.statistika.dto.ImportResponse;
import com.ommp.statistika.entity.Escale;
import com.ommp.statistika.exception.BusinessRuleException;
import com.ommp.statistika.repository.EscaleRepository;
import com.ommp.statistika.repository.ManifesteRepository;
import com.ommp.statistika.repository.NavireRepository;
import com.ommp.statistika.repository.PortRepository;
import com.ommp.statistika.security.UserPrincipal;
import com.ommp.statistika.service.impl.DataImportServiceImpl;
import com.ommp.statistika.service.impl.EscaleServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EscaleServiceImplTest {

    @Test
    void shouldRejectEscaleWhenExitBeforeEntry() {
        EscaleRepository escaleRepository = Mockito.mock(EscaleRepository.class);
        PortRepository portRepository = Mockito.mock(PortRepository.class);
        NavireRepository navireRepository = Mockito.mock(NavireRepository.class);
        ManifesteRepository manifesteRepository = Mockito.mock(ManifesteRepository.class);

        EscaleServiceImpl service = new EscaleServiceImpl(
            escaleRepository,
            portRepository,
            navireRepository,
            manifesteRepository
        );

        EscaleRequest request = new EscaleRequest();
        request.setNumPasseport("P-001");
        request.setDateArriveeRade(LocalDate.now());
        request.setDateHeureEntree(LocalDateTime.now().plusHours(2));
        request.setDateHeureSortie(LocalDateTime.now().plusHours(1));
        request.setPortId(1L);
        request.setNavireId(1L);

        assertThrows(BusinessRuleException.class, () -> service.validateDates(request));
    }

    @Test
    void shouldFallbackToCsvParsingWhenFileIsNotAnExcelWorkbook() throws Exception {
        EscaleRepository escaleRepository = Mockito.mock(EscaleRepository.class);
        PortRepository portRepository = Mockito.mock(PortRepository.class);
        DataImportServiceImpl service = new DataImportServiceImpl(
            escaleRepository,
            portRepository,
            Mockito.mock(com.ommp.statistika.repository.UtilisateurRepository.class)
        );

        Mockito.when(escaleRepository.save(Mockito.any(Escale.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        byte[] content = "PR_CODE;DD_ARR_RADE\nABC;2024-01-01\n".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "sample.txt",
            "text/plain",
            content
        );

        ImportResponse response = service.importFileWithPeriod(file, "01-01-2024", "31-12-2024", null);

        assertEquals(1, response.getImportees());
        assertTrue(response.getErreurs().stream()
            .noneMatch(error -> error.getMessage().contains("Erreur de lecture du fichier Excel")));
    }

    @Test
    void shouldCleanMissingNumericValuesAndRejectDuplicates() throws Exception {
        EscaleRepository escaleRepository = Mockito.mock(EscaleRepository.class);
        PortRepository portRepository = Mockito.mock(PortRepository.class);
        DataImportServiceImpl service = new DataImportServiceImpl(
            escaleRepository,
            portRepository,
            Mockito.mock(com.ommp.statistika.repository.UtilisateurRepository.class)
        );

        Mockito.when(escaleRepository.save(Mockito.any(Escale.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        byte[] content = String.join("\n",
            "PR_CODE;DD_ARR_RADE;TGR;CABS",
            "ABC;2024-01-01;;10",
            "ABC;2024-01-01;15;10",
            "XYZ;2024-01-02;20;"
        ).getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "sample.csv",
            "text/csv",
            content
        );

        ImportResponse response = service.importFileWithPeriod(file, "01-01-2024", "31-12-2024", null);

        ArgumentCaptor<Escale> escaleCaptor = ArgumentCaptor.forClass(Escale.class);
        Mockito.verify(escaleRepository, Mockito.times(2)).save(escaleCaptor.capture());

        List<Escale> savedEscales = escaleCaptor.getAllValues();
        assertEquals(2, response.getImportees());
        assertEquals(1, response.getRejetees());
        assertTrue(savedEscales.stream().anyMatch(e -> e.getTgr() != null && e.getTgr().equals(0.0)));
        assertTrue(savedEscales.stream().anyMatch(e -> e.getCabs() != null && e.getCabs().equals(0L)));
    }

    @Test
    void shouldRejectRowWhenAgentPortDoesNotMatchAssignedPort() throws Exception {
        EscaleRepository escaleRepository = Mockito.mock(EscaleRepository.class);
        PortRepository portRepository = Mockito.mock(PortRepository.class);
        DataImportServiceImpl service = new DataImportServiceImpl(
            escaleRepository,
            portRepository,
            Mockito.mock(com.ommp.statistika.repository.UtilisateurRepository.class)
        );

        Mockito.when(escaleRepository.save(Mockito.any(Escale.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        UserPrincipal principal = new UserPrincipal(
            1L,
            "agent@example.com",
            "password",
            "PORT_A",
            List.of(new SimpleGrantedAuthority("AGENT_PORT"))
        );
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
            principal,
            null,
            principal.getAuthorities()
        ));

        try {
            byte[] content = String.join("\n",
                "PR_CODE;DD_ARR_RADE;PORT_NUM",
                "ABC;2024-01-01;PORT_B",
                "XYZ;2024-01-02;PORT_A"
            ).getBytes(StandardCharsets.UTF_8);
            MockMultipartFile file = new MockMultipartFile(
                "file",
                "sample.csv",
                "text/csv",
                content
            );

            ImportResponse response = service.importFileWithPeriod(file, "01-01-2024", "31-12-2024", principal);

            assertEquals(1, response.getImportees());
            assertEquals(1, response.getRejetees());
            assertTrue(response.getErreurs().stream()
                .anyMatch(error -> error.getMessage().contains("port non autorisé")));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
