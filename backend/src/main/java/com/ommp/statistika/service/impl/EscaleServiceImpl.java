package com.ommp.statistika.service.impl;

import com.ommp.statistika.dto.EscaleRequest;
import com.ommp.statistika.exception.BusinessRuleException;
import com.ommp.statistika.repository.EscaleRepository;
import com.ommp.statistika.repository.ManifesteRepository;
import com.ommp.statistika.repository.NavireRepository;
import com.ommp.statistika.repository.PortRepository;
import com.ommp.statistika.service.EscaleService;
import org.springframework.stereotype.Service;

@Service
public class EscaleServiceImpl implements EscaleService {

    private final EscaleRepository escaleRepository;
    private final PortRepository portRepository;
    private final NavireRepository navireRepository;
    private final ManifesteRepository manifesteRepository;

    public EscaleServiceImpl(EscaleRepository escaleRepository,
                             PortRepository portRepository,
                             NavireRepository navireRepository,
                             ManifesteRepository manifesteRepository) {
        this.escaleRepository = escaleRepository;
        this.portRepository = portRepository;
        this.navireRepository = navireRepository;
        this.manifesteRepository = manifesteRepository;
    }

    @Override
    public void validateDates(EscaleRequest request) {
        if (request.getDateHeureEntree() != null
            && request.getDateHeureSortie() != null
            && request.getDateHeureSortie().isBefore(request.getDateHeureEntree())) {
            throw new BusinessRuleException("La date de sortie ne peut pas être antérieure à la date d'entrée");
        }
    }
}
