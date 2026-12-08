package com.ommp.statistika.repository;

import com.ommp.statistika.entity.RefreshToken;
import com.ommp.statistika.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteAllByUtilisateur(Utilisateur utilisateur);
}
