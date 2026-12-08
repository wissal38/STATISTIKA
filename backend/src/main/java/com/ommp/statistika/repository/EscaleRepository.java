package com.ommp.statistika.repository;

import com.ommp.statistika.entity.Escale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EscaleRepository extends JpaRepository<Escale, Long> {
    boolean existsByPrCodeAndPrAnAndPortNum(String prCode, String prAn, String portNum);

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Escale e " +
           "WHERE e.prCode = :prCode AND e.prAn = :prAn AND e.portNum = :portNum AND e.ddArrRade = :ddArrRade")
    boolean existsByBusinessKey(@Param("prCode") String prCode, 
                                @Param("prAn") String prAn, 
                                @Param("portNum") String portNum,
                                @Param("ddArrRade") LocalDate ddArrRade);

    long countByPortNum(String portNum);

    List<Escale> findByPortNum(String portNum);

    @Query("SELECT COUNT(e) FROM Escale e WHERE e.ddArrRade BETWEEN :startDate AND :endDate " +
           "AND (:portCode IS NULL OR e.portNum = :portCode)")
    long countByDateRangeAndPort(@Param("startDate") LocalDate startDate, 
                                  @Param("endDate") LocalDate endDate,
                                  @Param("portCode") String portCode);

    @Query("SELECT e FROM Escale e WHERE e.ddArrRade BETWEEN :startDate AND :endDate " +
           "AND (:portCode IS NULL OR e.portNum = :portCode)")
    List<Escale> findByDateRangeAndPort(@Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate,
                                         @Param("portCode") String portCode);

    Optional<Escale> findByNumPasseport(String numPasseport);
    Optional<Escale> findByPrCode(String prCode);
}
