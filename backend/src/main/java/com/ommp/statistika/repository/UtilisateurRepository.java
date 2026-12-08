package com.ommp.statistika.repository;

import com.ommp.statistika.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmail(String email);
    
    @Query("SELECT u FROM Utilisateur u LEFT JOIN FETCH u.port WHERE u.id = :id")
    Optional<Utilisateur> findByIdWithPort(Long id);
    
    @Query("SELECT u FROM Utilisateur u LEFT JOIN FETCH u.port WHERE u.email = :email")
    Optional<Utilisateur> findByEmailWithPort(String email);
}
