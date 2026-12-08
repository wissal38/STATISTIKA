package com.ommp.statistika.security;

import com.ommp.statistika.entity.Utilisateur;
import com.ommp.statistika.repository.UtilisateurRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.findByEmailWithPort(email)
            .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable pour l'email : " + email));
        return UserPrincipal.fromUtilisateur(utilisateur);
    }
}
