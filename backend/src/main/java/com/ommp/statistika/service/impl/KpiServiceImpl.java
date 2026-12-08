package com.ommp.statistika.service.impl;

import com.ommp.statistika.dto.KpiResult;
import com.ommp.statistika.entity.Escale;
import com.ommp.statistika.repository.EscaleRepository;
import com.ommp.statistika.repository.PortRepository;
import com.ommp.statistika.service.KpiService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class KpiServiceImpl implements KpiService {

    private final EscaleRepository escaleRepository;
    private final PortRepository portRepository;

    public KpiServiceImpl(EscaleRepository escaleRepository, PortRepository portRepository) {
        this.escaleRepository = escaleRepository;
        this.portRepository = portRepository;
    }

    @Override
    public KpiResult calculateKpis(LocalDate startDate, LocalDate endDate) {
        KpiResult result = new KpiResult();
        result.setPeriodStart(startDate);
        result.setPeriodEnd(endDate);

        List<Escale> escales = escaleRepository.findAll();
        if (startDate != null && endDate != null) {
            escales = escales.stream()
                .filter(e -> e.getDdArrRade() != null && 
                    !e.getDdArrRade().isBefore(startDate) &&
                    !e.getDdArrRade().isAfter(endDate))
                .collect(Collectors.toList());
        }

        result.setTotalEscales(escales.size());
        result.setTotalRowsProcessed(escales.size());
        result.setSuccessfulImports(escales.size());
        result.setFailedImports(0);
        result.setRejectionRate(0);

        Map<String, Long> escalesParPort = escales.stream()
            .filter(e -> e.getPort() != null)
            .collect(Collectors.groupingBy(e -> e.getPort().getCodePort(), Collectors.counting()));

        escalesParPort.forEach((portCode, count) -> result.getEscalesParPort().put(portCode, count.intValue()));

        Map<String, Double> tonnageTotalParPort = escales.stream()
            .filter(e -> e.getPort() != null)
            .collect(Collectors.groupingBy(
                e -> e.getPort().getCodePort(),
                Collectors.summingDouble(e -> e.getTgr() == null ? 0.0 : e.getTgr())
            ));

        tonnageTotalParPort.forEach(result.getTonnageTotalParPort()::put);

        Map<String, Double> tonnageImportParPort = tonnageTotalParPort;
        Map<String, Double> tonnageExportParPort = new LinkedHashMap<>();
        tonnageTotalParPort.forEach((k, v) -> tonnageExportParPort.put(k, 0.0));
        result.setTonnageImportParPort(tonnageImportParPort);
        result.setTonnageExportParPort(tonnageExportParPort);

        Map<String, Integer> passagersParPort = escales.stream()
            .filter(e -> e.getPort() != null)
            .collect(Collectors.groupingBy(
                e -> e.getPort().getCodePort(),
                Collectors.summingInt(e -> e.getCabs() == null ? 0 : Math.toIntExact(e.getCabs()))
            ))
            .entrySet().stream()
            .sorted(Comparator.comparingInt(Map.Entry::getValue))
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (a, b) -> a,
                LinkedHashMap::new
            ));

        passagersParPort.forEach(result.getPassagersParPort()::put);

        Map<String, Integer> cargoByNsh = escales.stream()
            .collect(Collectors.groupingBy(
                Escale::getCport,
                Collectors.summingInt(e -> 1)
            ));
        cargoByNsh.forEach(result.getCargoByNsh()::put);

        return result;
    }
}
