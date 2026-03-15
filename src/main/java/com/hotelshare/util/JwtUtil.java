package com.hotelshare.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {
    
    private static final String SECRET = "HotelShareSystemSecretKeyForJWTTokenGeneration2024";
    private static final long EXPIRATION = 86400000; // 24小时
    
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());
    
    public String generateToken(Integer userId, String username, Integer role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);
        
        return Jwts.builder()
                .claims(claims)
                .subject(String.valueOf(userId))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(key)
                .compact();
    }
    
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    public Integer getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        Object userId = claims.get("userId");
        if (userId == null) {
            return null;
        }
        // 处理不同数字类型
        if (userId instanceof Integer) {
            return (Integer) userId;
        } else if (userId instanceof Long) {
            return ((Long) userId).intValue();
        } else if (userId instanceof String) {
            return Integer.parseInt((String) userId);
        }
        return null;
    }
    
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }
    
    public Integer getRoleFromToken(String token) {
        Claims claims = parseToken(token);
        Object role = claims.get("role");
        if (role == null) {
            return null;
        }
        // 处理不同数字类型
        if (role instanceof Integer) {
            return (Integer) role;
        } else if (role instanceof Long) {
            return ((Long) role).intValue();
        } else if (role instanceof String) {
            return Integer.parseInt((String) role);
        }
        return null;
    }
}
