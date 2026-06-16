package com.gamehub;

import com.gamehub.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JWT 工具类测试
 */
@SpringBootTest
public class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    public void testGenerateAndParseToken() {
        String token = jwtUtil.generateToken(1L, "admin", "ADMIN");

        assertNotNull(token);
        assertTrue(jwtUtil.validateToken(token));
        assertEquals(1L, jwtUtil.getUserIdFromToken(token));
        assertEquals("admin", jwtUtil.getUsernameFromToken(token));
        assertEquals("ADMIN", jwtUtil.getRoleFromToken(token));
    }

    @Test
    public void testInvalidToken() {
        assertFalse(jwtUtil.validateToken("invalid_token_string"));
    }

    @Test
    public void testTokenExpiration() {
        String token = jwtUtil.generateToken(1L, "user", "USER");
        assertFalse(jwtUtil.isTokenExpired(token));
    }
}
