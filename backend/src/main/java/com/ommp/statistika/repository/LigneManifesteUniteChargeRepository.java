package com.ommp.statistika.repository;

import com.ommp.statistika.entity.LigneManifesteUniteCharge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LigneManifesteUniteChargeRepository extends JpaRepository<LigneManifesteUniteCharge, Long> {
    List<LigneManifesteUniteCharge> findByLigneManifesteLcId(Long lcId);
}
