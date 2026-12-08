package com.ommp.statistika.repository;

import com.ommp.statistika.entity.PassagerVehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PassagerVehiculeRepository extends JpaRepository<PassagerVehicule, Long> {

    @Query("SELECT pv FROM PassagerVehicule pv " +
           "JOIN pv.escale e " +
           "WHERE e.ddArrRade BETWEEN :startDate AND :endDate " +
           "AND (:portCode IS NULL OR e.portNum = :portCode) " +
           "AND pv.valide = true")
    List<PassagerVehicule> findByDateRangePortAndValide(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("portCode") String portCode);
}
