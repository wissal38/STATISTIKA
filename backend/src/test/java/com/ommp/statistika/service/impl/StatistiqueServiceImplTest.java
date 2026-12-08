package com.ommp.statistika.service.impl;

import com.ommp.statistika.entity.Escale;
import com.ommp.statistika.repository.EscaleRepository;
import com.ommp.statistika.repository.PassagerVehiculeRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StatistiqueServiceImplTest {

    @Test
    void calculatesStatisticsForExactCrossYearPeriodAndPort() {
        EscaleRepository escaleRepository = mock(EscaleRepository.class);
        PassagerVehiculeRepository passengerRepository = mock(PassagerVehiculeRepository.class);
        LocalDate start = LocalDate.of(2025, 12, 31);
        LocalDate end = LocalDate.of(2026, 1, 2);
        when(escaleRepository.countByDateRangeAndPort(start, end, "RD")).thenReturn(2L);
        when(escaleRepository.findByDateRangeAndPort(start, end, "RD")).thenReturn(List.of(
                Escale.builder()
                        .ddArrRade(LocalDate.of(2026, 1, 1))
                        .ddhhEntree(LocalDateTime.of(2026, 1, 1, 8, 0))
                        .ddhhSortie(LocalDateTime.of(2026, 1, 2, 8, 0))
                        .build()
        ));
        when(passengerRepository.findByDateRangePortAndValide(start, end, "RD")).thenReturn(List.of());

        StatistiqueServiceImpl service = new StatistiqueServiceImpl(escaleRepository, passengerRepository);

        Map<String, Object> statistics = service.getStatistiquesParPeriode("RD", start, end);

        Map<String, Object> trafic = (Map<String, Object>) statistics.get("traficGeneral");
        Map<String, Object> escaleMoyenne = (Map<String, Object>) statistics.get("escaleMoyenne");
        assertEquals(2L, trafic.get("escales"));
        assertEquals(24.0, escaleMoyenne.get("dureeMoyenneHeures"));
        assertTrue((Boolean) escaleMoyenne.get("disponible"));
        assertTrue((Boolean) statistics.get("portFilterApplied"));
        assertEquals("RD", statistics.get("portCode"));
        verify(escaleRepository, times(2)).countByDateRangeAndPort(start, end, "RD");
        verify(passengerRepository).findByDateRangePortAndValide(start, end, "RD");
    }

    @Test
    void rejectsInvalidDateRanges() {
        StatistiqueServiceImpl service = new StatistiqueServiceImpl(
                mock(EscaleRepository.class),
                mock(PassagerVehiculeRepository.class));

        assertThrows(IllegalArgumentException.class, () -> service.getStatistiquesParPeriode(
                "RD",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 1, 31)));
    }

    @Test
    void marksMetricsWithoutBusinessRulesAsUnavailableRatherThanZero() {
        StatistiqueServiceImpl service = new StatistiqueServiceImpl(
                mock(EscaleRepository.class),
                mock(PassagerVehiculeRepository.class));
        LocalDate start = LocalDate.of(2026, 1, 1);
        LocalDate end = LocalDate.of(2026, 1, 31);

        Map<String, Object> statistics = service.getStatistiquesParPeriode("RD", start, end);

        Map<String, Object> hydrocarbures = (Map<String, Object>) statistics.get("hydrocarbures");
        assertEquals(false, hydrocarbures.get("disponible"));
        assertTrue(((List<String>) statistics.get("indicateursIndisponibles"))
                .stream()
                .anyMatch(indicator -> indicator.startsWith("Hydrocarbures :")));
    }
}
