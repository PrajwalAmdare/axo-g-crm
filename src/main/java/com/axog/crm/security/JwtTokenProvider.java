package com.axog.crm.security;

import com.axog.crm.exception.UnauthorizedException;
import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration.ms}")
    private long jwtExpirationMs;

    @Value("${app.jwt.contractor.expiration.ms:7776000000}")
    private long contractorJwtExpirationMs;

    @Value("${app.jwt.refresh.expiration.ms}")
    private long jwtRefreshExpirationMs;

    public String generateToken(String username, String role, String districts) {
        long ttlMs = "CONTRACTOR".equalsIgnoreCase(role) && contractorJwtExpirationMs > 0
                ? contractorJwtExpirationMs
                : jwtExpirationMs;
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .claim("districts", districts)
                .claim("type", "ACCESS")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ttlMs))
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }

    public String generateRefreshToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .claim("type", "REFRESH")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtRefreshExpirationMs))
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String getRoleFromToken(String token) {
        return (String) Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody()
                .get("role");
    }

    public String getDistrictsFromToken(String token) {
        return (String) Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody()
                .get("districts");
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token);
            return true;
        } catch (ExpiredJwtException e) {
            throw new UnauthorizedException("JWT token expired");
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthorizedException("Invalid JWT token");
        }
    }

    public Long getContractorIdFromToken(String token) {
        String subject = getUsernameFromToken(token);
        // subject format: "contractor_123"
        if (subject != null && subject.startsWith("contractor_")) {
            return Long.parseLong(subject.replace("contractor_", ""));
        }
        return null;
    }
}
