package com.ommp.statistika.service.impl;

import com.ommp.statistika.dto.PassagerVehiculeRequest;
import com.ommp.statistika.entity.PassagerVehicule;
import com.ommp.statistika.service.PassagerService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PassagerServiceImpl implements PassagerService {

    @Override
    public PassagerVehicule save(PassagerVehiculeRequest request) {
        return PassagerVehicule.builder()
            .dateSaisie(LocalDate.now())
            .nbrPassEmbarques(request.getNbrePassagers())
            .nbrVehiculesMontants(request.getNbreVehicules())
            .nbrVehiculesDescendants(request.getNbreMotos())
            .build();
    }

    @Override
    public List<PassagerVehicule> findByPortCode(String portCode) {
        return List.of();
    }
}
