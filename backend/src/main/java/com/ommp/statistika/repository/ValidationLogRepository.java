package com.ommp.statistika.repository;

import com.ommp.statistika.entity.ValidationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ValidationLogRepository extends JpaRepository<ValidationLog, Long> {
    List<ValidationLog> findByEntiteAndEntiteId(String entite, Long entiteId);
}
