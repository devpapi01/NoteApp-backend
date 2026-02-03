package com.noteapp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecureDigestAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    @Value("${jwt.refresh-expiration}")

    private Long refreshExpiration;

    private final SecureDigestAlgorithm<SecretKey, SecretKey> algorithm = Jwts.SIG.HS256;

    private SecretKey getSignInKey(){
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateAccessToken(Long userId, String email){
        return Jwts.builder().subject(userId.toString())
                .claim("email", email)
                .claim("type", "access").issuedAt(new Date()).expiration(
                        new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(),algorithm)
                .compact();
    }

    public String generateRefreshToken(Long userId){
        return Jwts.builder()
                .subject(userId.toString())
                .claim("type", "refresh")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+refreshExpiration))
                .signWith(getSignInKey(),algorithm)
                .compact();
    }

    public Claims extractCLaims(String token){
        return Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long extractUserId(String token){

        return Long.parseLong(extractCLaims(token).getSubject()) ;
    }

    public String extractEmail(String token){

        return extractCLaims(token).get("email", String.class);
    }

    public boolean isTokenValid(String token) {
        try {
            extractCLaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isTokenExpired(String token) {
        return extractCLaims(token).getExpiration().before(new Date());
    }

}
