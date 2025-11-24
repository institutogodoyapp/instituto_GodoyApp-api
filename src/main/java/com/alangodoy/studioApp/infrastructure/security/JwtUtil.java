package com.alangodoy.studioApp.infrastructure.security;

import com.alangodoy.studioApp.infrastructure.exception.DadosInvalidosException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraAuth.entity.Usuario;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class JwtUtil {

    // Chave secreta usada para assinar e verificar tokens JWT
    @Value("${jwt.secret}")
    private String secretKey;
    @Value("${jwt.expiration:120000}") // 1 hora padrão
    private long expirationTime;

    @Value("${jwt.refresh.expiration:604800000}") // 7 dias padrão
    private long refreshExpirationTime;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(Usuario usuario) {
        return generateToken(usuario, expirationTime);
    }

    public String generateRefreshToken(Usuario usuario) {
        return generateToken(usuario, refreshExpirationTime);
    }


    private String generateToken(Usuario usuario, long expirationTime) {
        try {
            SecretKey key = getSigningKey();

            return Jwts.builder()
                    .subject(usuario.getEmail())
                    .claim("roles", List.of("ROLE_" + usuario.getRole().name()))
                    .claim("type", expirationTime == refreshExpirationTime ? "refresh" : "access")
                    .issuedAt(new Date())
                    .expiration(new Date(System.currentTimeMillis() + expirationTime))
                    .signWith(key, Jwts.SIG.HS256)
                    .compact();
        } catch (Exception e) {
            throw new DadosInvalidosException("Falha ao gerar token JWT");
        }


    }


    public List<String> extractRoles(String token) {
        SecretKey key = getSigningKey();

        log.info("Extracting roles{}", token);
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        log.info("Extracting claims from token: {}", key);

        return claims.get("roles", List.class);
    }




    public Claims extractClaims(String token) throws JwtException {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token não pode ser nulo ou vazio");
        }

        log.info("Extracting claims from token: {}", token);

        SecretKey key = getSigningKey();
        log.info("Extracting, key: {}", key);
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extrairEmailToken(String token) {
        try {
            Claims claims = extractClaims(token);
            String subject = claims.getSubject();

            if (subject == null || subject.trim().isEmpty()) {
                throw new JwtException("Subject do token está vazio ou nulo");
            }

            return subject;

        } catch (JwtException e) {
            // Log apropriado aqui
            throw e;
        } catch (Exception e) {
            // Log para exceções inesperadas
            throw new JwtException("Erro ao extrair email do token", e);
        }
    }

    // Verifica se o token JWT está expirado
    public boolean isTokenExpired(String token) {
        // Compara a data de expiração do token com a data atual
        return extractClaims(token).getExpiration().before(new Date());
    }

    public String getTokenType(String token) {
        Claims claims = extractClaims(token);
        return claims.get("type", String.class);
    }

    public boolean isRefreshToken(String token) {
        return "refresh".equals(getTokenType(token));
    }

    // Valida o token JWT verificando o nome de usuário e se o token não está expirado
    public boolean validateToken(String token, String username) {
        // Extrai o nome de usuário do token
        final String extractedUsername = extrairEmailToken(token);
        // Verifica se o nome de usuário do token corresponde ao fornecido e se o token não está expirado
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }
}