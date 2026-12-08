package com.ommp.statistika.service.impl;

import com.ommp.statistika.entity.Escale;
import com.ommp.statistika.repository.EscaleRepository;
import com.ommp.statistika.repository.PassagerVehiculeRepository;
import com.ommp.statistika.service.StatistiqueService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatistiqueServiceImpl implements StatistiqueService {

    private final EscaleRepository escaleRepository;
    private final PassagerVehiculeRepository passagerVehiculeRepository;

    public StatistiqueServiceImpl(
            EscaleRepository escaleRepository,
            PassagerVehiculeRepository passagerVehiculeRepository) {
        this.escaleRepository = escaleRepository;
        this.passagerVehiculeRepository = passagerVehiculeRepository;
    }

    private Map<String, Object> withPortContext(String portCode, Map<String, Object> payload) {
        Map<String, Object> enriched = new LinkedHashMap<>(payload);
        boolean shouldApplyFilter = portCode != null && !portCode.isBlank();
        enriched.put("portCode", portCode);
        enriched.put("portFilterApplied", shouldApplyFilter);
        return enriched;
    }

    private List<Map<String, Object>> withPortContext(String portCode, List<Map<String, Object>> payload) {
        boolean shouldApplyFilter = portCode != null && !portCode.isBlank();
        return payload.stream()
            .map(item -> {
                Map<String, Object> enriched = new LinkedHashMap<>(item);
                enriched.put("portCode", portCode);
                enriched.put("portFilterApplied", shouldApplyFilter);
                return enriched;
            })
            .toList();
    }

    private LocalDate getStartDate(Integer annee, Integer moisDebut) {
        return LocalDate.of(annee, moisDebut, 1);
    }

    private LocalDate getEndDate(Integer annee, Integer moisFin) {
        return LocalDate.of(annee, moisFin, 1).plusMonths(1).minusDays(1);
    }

    @Override
    public Map<String, Object> getStatistiquesParPeriode(String portCode, LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null || dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La période statistique est invalide");
        }

        Map<String, Object> hydrocarbures = getHydrocarburesForPeriod(portCode);
        Map<String, Object> conteneurs = getConteneursGeneralForPeriod(portCode);
        Map<String, Object> unitesRoulantes = getUnitesRoulantesForPeriod(portCode);
        Map<String, Object> passagers = getPassagersForPeriod(portCode, dateDebut, dateFin);
        Map<String, Object> attenteRade = getAttenteRadeForPeriod(portCode);
        Map<String, Object> escaleMoyenne = getEscaleMoyenneForPeriod(portCode, dateDebut, dateFin);
        Map<String, Object> tauxOccupation = getTauxOccupationForPeriod(portCode);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("dashboardKpis", Map.of(
                "kpis", getDashboardKpisForPeriod(portCode, dateDebut, dateFin)));
        data.put("portCode", portCode);
        data.put("portFilterApplied", portCode != null && !portCode.isBlank());
        data.put("traficGeneral", getTraficGeneralForPeriod(portCode, dateDebut, dateFin));
        data.put("hydrocarbures", hydrocarbures);
        data.put("traficParPays", withPortContext(portCode, List.of()));
        data.put("traficParPavillon", withPortContext(portCode, List.of()));
        data.put("conteneursGeneral", conteneurs);
        data.put("unitesRoulantes", unitesRoulantes);
        data.put("passagers", passagers);
        data.put("attenteRade", attenteRade);
        data.put("escaleMoyenne", escaleMoyenne);
        data.put("tauxOccupation", tauxOccupation);

        List<String> indicateursIndisponibles = new ArrayList<>();
        addUnavailable(indicateursIndisponibles, "Hydrocarbures", hydrocarbures);
        addUnavailable(indicateursIndisponibles, "Conteneurs", conteneurs);
        addUnavailable(indicateursIndisponibles, "Unités roulantes", unitesRoulantes);
        addUnavailable(indicateursIndisponibles, "Attente en rade", attenteRade);
        addUnavailable(indicateursIndisponibles, "Durée moyenne d’escale", escaleMoyenne);
        addUnavailable(indicateursIndisponibles, "Occupation des quais", tauxOccupation);
        indicateursIndisponibles.add("Trafic par pays, pavillon et type de navire : calcul non implémenté.");
        data.put("indicateursIndisponibles", indicateursIndisponibles);
        return data;
    }

    private void addUnavailable(
            List<String> unavailable, String label, Map<String, Object> metric) {
        if (Boolean.FALSE.equals(metric.get("disponible"))) {
            unavailable.add(label + " : " + metric.get("raison"));
        }
    }

    @Override
    public List<Map<String, Object>> getDashboardKpis(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return getDashboardKpisForPeriod(
                portCode,
                getStartDate(annee, moisDebut),
                getEndDate(annee, moisFin));
    }

    @Override
    public Map<String, Object> getTraficGeneral(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return getTraficGeneralForPeriod(
                portCode,
                getStartDate(annee, moisDebut),
                getEndDate(annee, moisFin));
    }

    @Override
    public Map<String, Object> getHydrocarbures(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return getHydrocarburesForPeriod(portCode);
    }

    private List<Map<String, Object>> getDashboardKpisForPeriod(
            String portCode, LocalDate startDate, LocalDate endDate) {
        long escaleCount = escaleRepository.countByDateRangeAndPort(startDate, endDate, portCode);
        return withPortContext(portCode, List.of(
                Map.<String, Object>of("label", "Escales", "valeur", escaleCount, "periode", "Période sélectionnée"),
                Map.<String, Object>of("label", "Période", "valeur", startDate + " - " + endDate,
                        "periode", "Période sélectionnée")));
    }

    private Map<String, Object> getTraficGeneralForPeriod(
            String portCode, LocalDate startDate, LocalDate endDate) {
        long escaleCount = escaleRepository.countByDateRangeAndPort(startDate, endDate, portCode);
        return withPortContext(portCode, Map.<String, Object>of("escales", escaleCount));
    }

    private Map<String, Object> getHydrocarburesForPeriod(String portCode) {
        return unavailableMetric(portCode,
                "Les codes de marchandises et les règles import/export doivent être définis.");
    }

    @Override
    public List<Map<String, Object>> getTraficParPays(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return withPortContext(portCode, List.of());
    }

    @Override
    public List<Map<String, Object>> getTraficParPavillon(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return withPortContext(portCode, List.of());
    }

    @Override
    public Map<String, Object> getConteneursGeneral(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return getConteneursGeneralForPeriod(portCode);
    }

    private Map<String, Object> getConteneursGeneralForPeriod(String portCode) {
        return unavailableMetric(portCode,
                "Les codes équipement et la règle plein/vide ne sont pas configurés.");
    }

    @Override
    public Map<String, Object> getUnitesRoulantesGeneral(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return getUnitesRoulantesForPeriod(portCode);
    }

    private Map<String, Object> getUnitesRoulantesForPeriod(String portCode) {
        return unavailableMetric(portCode,
                "Les codes de classification des unités roulantes doivent être définis.");
    }

    @Override
    public List<Map<String, Object>> getTraficNaviresParType(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return withPortContext(portCode, List.of());
    }

    @Override
    public Map<String, Object> getPassagersTraffic(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return getPassagersForPeriod(
                portCode,
                getStartDate(annee, moisDebut),
                getEndDate(annee, moisFin));
    }

    private Map<String, Object> getPassagersForPeriod(
            String portCode, LocalDate startDate, LocalDate endDate) {
        
        // Query validated passenger records within date range and port filter
        List<com.ommp.statistika.entity.PassagerVehicule> passagerRecords = passagerVehiculeRepository
                .findByDateRangePortAndValide(startDate, endDate, portCode);
        
        // Calculate passenger movements from validated records.
        int totalPassagers = 0;
        int passagersEmbarques = 0;
        int passagersDebarques = 0;
        
        for (com.ommp.statistika.entity.PassagerVehicule pv : passagerRecords) {
            // Sum embarked and disembarked passengers
            int embarques = pv.getNbrPassEmbarques() != null ? pv.getNbrPassEmbarques() : 0;
            int debarques = pv.getNbrPassDebarques() != null ? pv.getNbrPassDebarques() : 0;
            passagersEmbarques += embarques;
            passagersDebarques += debarques;
            totalPassagers += embarques + debarques;
        }
        
        return withPortContext(portCode, Map.<String, Object>of(
            "disponible", true,
            "totalPassagers", totalPassagers,
            "passagersEmbarques", passagersEmbarques,
            "passagersDebarques", passagersDebarques,
            "classificationDisponible", false
        ));
    }

    @Override
    public Map<String, Object> getAttenteRade(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return getAttenteRadeForPeriod(portCode);
    }

    @Override
    public Map<String, Object> getEscaleMoyenne(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return getEscaleMoyenneForPeriod(
                portCode,
                getStartDate(annee, moisDebut),
                getEndDate(annee, moisFin));
    }

    @Override
    public Map<String, Object> getTauxOccupationQuais(String portCode, Integer annee, Integer moisDebut, Integer moisFin) {
        return getTauxOccupationForPeriod(portCode);
    }

    private Map<String, Object> getAttenteRadeForPeriod(String portCode) {
        return unavailableMetric(portCode,
                "L’heure d’arrivée en rade n’est pas disponible avec la précision nécessaire.");
    }

    private Map<String, Object> getEscaleMoyenneForPeriod(
            String portCode, LocalDate startDate, LocalDate endDate) {
        List<Escale> escales = escaleRepository.findByDateRangeAndPort(startDate, endDate, portCode);
        double totalMinutes = 0;
        int escalesMesurees = 0;

        for (Escale escale : escales) {
            if (escale.getDdhhEntree() == null || escale.getDdhhSortie() == null) {
                continue;
            }

            long dureeMinutes = Duration.between(escale.getDdhhEntree(), escale.getDdhhSortie()).toMinutes();
            if (dureeMinutes > 0) {
                totalMinutes += dureeMinutes;
                escalesMesurees++;
            }
        }

        if (escalesMesurees == 0) {
            return unavailableMetric(portCode,
                    "Aucune escale de la période ne possède des heures d’entrée et de sortie valides.");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("disponible", true);
        result.put("dureeMoyenneHeures", totalMinutes / escalesMesurees / 60.0);
        result.put("escalesMesurees", escalesMesurees);
        return withPortContext(portCode, result);
    }

    private Map<String, Object> getTauxOccupationForPeriod(String portCode) {
        return unavailableMetric(portCode,
                "Le nombre de quais disponibles et leur capacité ne sont pas configurés.");
    }

    private Map<String, Object> unavailableMetric(String portCode, String reason) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("disponible", false);
        result.put("raison", reason);
        return withPortContext(portCode, result);
    }
}
