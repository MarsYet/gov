package com.gov.chengdu.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expiration}")
    private long expiration;
    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    public String generateToken(Long userId, String username, String roleCode, String realName) {
        return JWT.create()
                .withSubject(String.valueOf(userId))
                .withClaim("username", username)
                .withClaim("roleCode", roleCode)
                .withClaim("realName", realName != null ? realName : username)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + expiration))
                .sign(Algorithm.HMAC256(secret));
    }

    public String generateRefreshToken(Long userId) {
        return JWT.create()
                .withSubject(String.valueOf(userId))
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + refreshExpiration))
                .sign(Algorithm.HMAC256(secret));
    }

    public DecodedJWT validateToken(String token) {
        return JWT.require(Algorithm.HMAC256(secret)).build().verify(token);
    }

    public Long getUserId(String token) {
        return Long.valueOf(validateToken(token).getSubject());
    }

    public String getUsername(String token) {
        return validateToken(token).getClaim("username").asString();
    }

    public String getRoleCode(String token) {
        return validateToken(token).getClaim("roleCode").asString();
    }

    public String getRealName(String token) {
        return validateToken(token).getClaim("realName").asString();
    }

    public boolean isExpired(String token) {
        try {
            return validateToken(token).getExpiresAt().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}
