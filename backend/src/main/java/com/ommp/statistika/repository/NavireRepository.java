package com.ommp.statistika.repository;

import com.ommp.statistika.entity.Navire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NavireRepository extends JpaRepository<Navire, Long> {
    Optional<Navire> findByImoNumber(String imoNumber);
}
