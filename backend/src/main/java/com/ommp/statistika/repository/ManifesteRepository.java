package com.ommp.statistika.repository;

import com.ommp.statistika.entity.Manifeste;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ManifesteRepository extends JpaRepository<Manifeste, Long> {
    List<Manifeste> findByEscaleNumPasse(Long numPasse);
    Optional<Manifeste> findByManNum(String manNum);
    boolean existsByManNum(String manNum);
}
