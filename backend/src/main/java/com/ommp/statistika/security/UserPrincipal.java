package com.ommp.statistika.security;

import com.ommp.statistika.entity.Role;
import com.ommp.statistika.entity.Utilisateur;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final String portCode;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(Long id, String email, String password, String portCode, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.portCode = portCode;
        this.authorities = authorities;
    }

    public static UserPrincipal fromUtilisateur(Utilisateur utilisateur) {
        Role role = utilisateur.getRole() != null ? utilisateur.getRole() : Role.ADMIN_DED;
        String portCode = null;
        if (utilisateur.getPort() != null) {
            portCode = utilisateur.getPort().getCodePort();
        }
        return new UserPrincipal(
            utilisateur.getId(),
            utilisateur.getEmail(),
            utilisateur.getMotDePasse(),
            portCode,
            List.of(new SimpleGrantedAuthority(role.name()))
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
