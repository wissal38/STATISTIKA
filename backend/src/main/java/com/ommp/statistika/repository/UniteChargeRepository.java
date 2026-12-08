package com.ommp.statistika.repository;

import com.ommp.statistika.entity.UniteCharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface UniteChargeRepository extends JpaRepository<UniteCharge, String> {

    @Query("SELECT uc FROM UniteCharge uc " +
           "JOIN uc.lignes lmuc " +
           "JOIN lmuc.ligneManifeste lm " +
           "JOIN lm.manifeste m " +
           "JOIN m.escale e " +
           "WHERE e.ddArrRade BETWEEN :startDate AND :endDate " +
           "AND (:portCode IS NULL OR e.portNum = :portCode) " +
           "AND uc.tequipCode IN :containerCodes")
    List<UniteCharge> findByDateRangePortAndContainerCodes(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("portCode") String portCode,
            @Param("containerCodes") List<String> containerCodes);

    @Query("SELECT uc FROM UniteCharge uc " +
           "JOIN uc.lignes lmuc " +
           "JOIN lmuc.ligneManifeste lm " +
           "JOIN lm.manifeste m " +
           "JOIN m.escale e " +
           "WHERE e.ddArrRade BETWEEN :startDate AND :endDate " +
           "AND (:portCode IS NULL OR e.portNum = :portCode) " +
           "AND (uc.tequipCode IN :rollingUnitCodes OR uc.typMan IN :rollingUnitCodes)")
    List<UniteCharge> findByDateRangePortAndRollingUnitCodes(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("portCode") String portCode,
            @Param("rollingUnitCodes") List<String> rollingUnitCodes);
}
