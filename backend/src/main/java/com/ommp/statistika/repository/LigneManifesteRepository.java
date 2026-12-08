package com.ommp.statistika.repository;

import com.ommp.statistika.entity.LigneManifeste;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LigneManifesteRepository extends JpaRepository<LigneManifeste, Long> {
    List<LigneManifeste> findByManifesteManId(Long manId);
    Optional<LigneManifeste> findByLmanId(String lmanId);

    @Query("SELECT lm FROM LigneManifeste lm " +
           "JOIN lm.manifeste m " +
           "JOIN m.escale e " +
           "WHERE e.ddArrRade BETWEEN :startDate AND :endDate " +
           "AND (:portCode IS NULL OR e.portNum = :portCode) " +
           "AND lm.typeMarchandise.code IN :hydrocarbonCodes")
    List<LigneManifeste> findByDateRangePortAndHydrocarbonTypes(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("portCode") String portCode,
            @Param("hydrocarbonCodes") List<String> hydrocarbonCodes);
}
