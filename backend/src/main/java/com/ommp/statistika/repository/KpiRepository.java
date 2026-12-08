package com.ommp.statistika.repository;

import com.ommp.statistika.entity.Kpi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface KpiRepository extends JpaRepository<Kpi, Long> {
    List<Kpi> findByPortIdAndPeriodeDebutLessThanEqualAndPeriodeFinGreaterThanEqual(Long portId, LocalDate debut, LocalDate fin);
}
