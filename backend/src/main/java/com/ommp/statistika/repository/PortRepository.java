package com.ommp.statistika.repository;

import com.ommp.statistika.entity.Port;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PortRepository extends JpaRepository<Port, Long> {
    Optional<Port> findByCodePort(String codePort);
    Optional<Port> findByLocode(String locode);
    Optional<Port> findByNomPortIgnoreCase(String nomPort);
}
