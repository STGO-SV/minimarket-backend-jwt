package com.minimarket;

import com.minimarket.security.util.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {
    private static final String SECRET = "minimarket-plus-test-secret-key-with-enough-length";

    @Test
    void generatesTokenForValidUser() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 3600000);
        UserDetails userDetails = userDetails("admin", "ROLE_ADMINISTRADOR");

        String token = jwtUtil.generateToken(userDetails);

        assertFalse(token.isBlank());
    }

    @Test
    void extractsUsername() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 3600000);
        UserDetails userDetails = userDetails("cajero", "ROLE_CAJERO");

        String token = jwtUtil.generateToken(userDetails);

        assertEquals("cajero", jwtUtil.extractUsername(token));
    }

    @Test
    void extractsAuthorities() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 3600000);
        UserDetails userDetails = userDetails("cliente", "ROLE_CLIENTE");

        String token = jwtUtil.generateToken(userDetails);

        assertEquals("ROLE_CLIENTE", jwtUtil.extractAuthorities(token).get(0));
    }

    @Test
    void validatesCorrectToken() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 3600000);
        UserDetails userDetails = userDetails("admin", "ROLE_ADMINISTRADOR");

        String token = jwtUtil.generateToken(userDetails);

        assertTrue(jwtUtil.validateToken(token, userDetails));
    }

    @Test
    void rejectsTamperedToken() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 3600000);
        UserDetails userDetails = userDetails("admin", "ROLE_ADMINISTRADOR");
        String token = jwtUtil.generateToken(userDetails);
        String tamperedToken = token.substring(0, token.length() - 2) + "xx";

        assertFalse(jwtUtil.validateToken(tamperedToken, userDetails));
    }

    @Test
    void rejectsExpiredToken() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, -1000);
        UserDetails userDetails = userDetails("admin", "ROLE_ADMINISTRADOR");

        String token = jwtUtil.generateToken(userDetails);

        assertFalse(jwtUtil.validateToken(token, userDetails));
    }

    @Test
    void returnsEmptyAuthoritiesWhenClaimIsMissing() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 3600000);
        String token = Jwts.builder()
                .subject("admin")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();

        assertTrue(jwtUtil.extractAuthorities(token).isEmpty());
    }

    @Test
    void filtersNonStringAuthorities() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 3600000);
        String token = Jwts.builder()
                .subject("admin")
                .claim("authorities", List.of(1, "ROLE_ADMINISTRADOR"))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();

        assertEquals(List.of("ROLE_ADMINISTRADOR"), jwtUtil.extractAuthorities(token));
    }

    @Test
    void rejectsTokenForDifferentUsername() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 3600000);
        UserDetails userDetails = userDetails("admin", "ROLE_ADMINISTRADOR");
        UserDetails otherUser = userDetails("other", "ROLE_ADMINISTRADOR");

        String token = jwtUtil.generateToken(userDetails);

        assertFalse(jwtUtil.validateToken(token, otherUser));
    }

    private UserDetails userDetails(String username, String authority) {
        return User.withUsername(username)
                .password("password")
                .authorities(authority)
                .build();
    }
}
