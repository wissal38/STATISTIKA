package com.ommp.statistika.service;

import com.ommp.statistika.dto.PassagerVehiculeRequest;
import com.ommp.statistika.entity.PassagerVehicule;

import java.util.List;

public interface PassagerService {
    PassagerVehicule save(PassagerVehiculeRequest request);
    List<PassagerVehicule> findByPortCode(String portCode);
}
