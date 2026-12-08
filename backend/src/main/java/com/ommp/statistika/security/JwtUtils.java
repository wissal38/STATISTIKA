package com.ommp.statistika.security;

import com.ommp.statistika.entity.Role;
import com.ommp.statistika.entity.Utilisateur;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {

    private final Key signingKey;
    private final long expirationMillis;

    public JwtUtils(@Value("${jwt.secret}") String secret,
                    @Value("${jwt.expiration}") long expirationMillis) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationMillis = expirationMillis;
    }

    public String generateToken(Utilisateur utilisateur) {
        Date now = new Date();
        Role role = utilisateur.getRole() != null ? utilisateur.getRole() : Role.ADMIN_DED;
        return Jwts.builder()
            .setSubject(utilisateur.getEmail())
            .claim("email", utilisateur.getEmail())
            .claim("role", role.name())
            .claim("portCode", utilisateur.getPortCode())
            .setIssuedAt(now)
            .setExpiration(new Date(now.getTime() + expirationMillis))
            .signWith(signingKey, SignatureAlgorithm.HS256)
            .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public String getEmailFromToken(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(token).getBody();
        return claims.getSubject();
    }

    public long getExpirationMillis() {
        return expirationMillis;
    }
}
