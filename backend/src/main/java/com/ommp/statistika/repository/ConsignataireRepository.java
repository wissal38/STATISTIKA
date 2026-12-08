package com.ommp.statistika.repository;

import com.ommp.statistika.entity.Consignataire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConsignataireRepository extends JpaRepository<Consignataire, Long> {
    Optional<Consignataire> findByCodeConsg(String codeConsg);
}
