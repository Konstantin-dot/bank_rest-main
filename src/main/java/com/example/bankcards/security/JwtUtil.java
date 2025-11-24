package com.example.bankcards.security;

import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * Утилита для работы с JWT-токенами.
 * <p>
 * Отвечает за генерацию токена, извлечение данных
 * и проверку подписи и срока действия токена.
 * </p>
 *
 * <p>
 * Использует алгоритм подписи <b>HS256</b>
 * и секретный ключ, считываемый из настроек приложения.
 * </p>
 */
@Component
public class JwtUtil {

    /** Секретный ключ, используемый для подписи JWT. */
    @Value("${security.jwt.secret}")
    private String jwtSecret;

    /** Время жизни JWT в миллисекундах. */
    @Value("${security.jwt.expiration-ms}")
    private long jwtExpirationMs;

    /**
     * Генерирует новый JWT-токен для указанного пользователя.
     *
     * @param username имя пользователя, которое помещается в поле subject
     * @return сгенерированный токен
     */
    public String generateToken(String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtExpirationMs);
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(SignatureAlgorithm.HS256, jwtSecret)
                .compact();
    }

    /**
     * Извлекает имя пользователя (subject) из JWT-токена.
     *
     * @param token JWT-токен
     * @return имя пользователя, содержащееся в токене
     */
    public String getUsernameFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Проверяет корректность JWT-токена:
     * <ul>
     *     <li>валидность подписи;</li>
     *     <li>целостность токена;</li>
     *     <li>не истёк ли срок действия.</li>
     * </ul>
     *
     * @param token JWT-токен
     * @return true — если токен действителен, иначе false
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(jwtSecret)
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}
