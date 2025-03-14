package com.boekenclub.boekenclub.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

@Slf4j
@Service
public class JwtService {

    @Value("${JWT_SECRET}")
    private String jwtSecret;

    public String generateJwt(UserDetails userDetails) {
        return Jwts
                .builder()
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public boolean validateJwtToken(String jwt) {
        try {
            log.info("JWT IS: {}", jwt);
            Jwts.parserBuilder().setSigningKey(getSignInKey()).build().parse(jwt);
            return true;
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token:{}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired:{}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported:{}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty:{}", e.getMessage());
        }
        return false;
    }
}
