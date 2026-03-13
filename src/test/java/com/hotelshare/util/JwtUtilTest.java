package com.hotelshare.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    private Integer userId;
    private String username;
    private Integer role;

    @BeforeEach
    public void setUp() {
        userId = 1;
        username = "testuser";
        role = 0;
    }

    @Test
    public void testGenerateToken() {
        String token = jwtUtil.generateToken(userId, username, role);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    public void testValidateToken() {
        String token = jwtUtil.generateToken(userId, username, role);
        boolean isValid = jwtUtil.validateToken(token);
        assertTrue(isValid);
    }

    @Test
    public void testGetUserIdFromToken() {
        String token = jwtUtil.generateToken(userId, username, role);
        Integer extractedUserId = jwtUtil.getUserIdFromToken(token);
        assertEquals(userId, extractedUserId);
    }

    @Test
    public void testGetUsernameFromToken() {
        String token = jwtUtil.generateToken(userId, username, role);
        String extractedUsername = jwtUtil.getUsernameFromToken(token);
        assertEquals(username, extractedUsername);
    }

    @Test
    public void testGetRoleFromToken() {
        String token = jwtUtil.generateToken(userId, username, role);
        Integer extractedRole = jwtUtil.getRoleFromToken(token);
        assertEquals(role, extractedRole);
    }

    @Test
    public void testParseToken() {
        String token = jwtUtil.generateToken(userId, username, role);
        Claims claims = jwtUtil.parseToken(token);
        assertNotNull(claims);
        assertEquals(userId, claims.get("userId", Integer.class));
        assertEquals(username, claims.get("username", String.class));
        assertEquals(role, claims.get("role", Integer.class));
    }
}
