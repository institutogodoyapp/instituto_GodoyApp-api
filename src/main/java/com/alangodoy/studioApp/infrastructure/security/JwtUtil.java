package com.alangodoy.studioApp.infrastructure.security;

import com.alangodoy.studioApp.infrastructure.exception.DadosInvalidosException;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraAuth.entity.Usuario;
import io.jsonwebtoken.*;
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
    @Value("${jwt.expiration:300000}") // 1 hora padrão
    private long expirationTime;

    @Value("${jwt.refresh.expiration:604800000}") // 7 dias padrão
    private long refreshExpirationTime;

    public String generateToken(Usuario usuario) {
        return generateToken(usuario, expirationTime);
    }

    public String generateRefreshToken(Usuario usuario) {
        return generateToken(usuario, refreshExpirationTime);
    }


    private String generateToken(Usuario usuario, long expirationTime) {
        try {
            // 1. Verificação de segurança da secretKey
            if (secretKey == null || secretKey.trim().isEmpty()) {
                throw new IllegalArgumentException("Secret key não pode ser nula ou vazia");
            }

            // 2. Conversão mais segura da chave
            SecretKey key = Keys.hmacShaKeyFor(
                    secretKey.getBytes(StandardCharsets.UTF_8)
            );

            // 3. Geração do token com tratamento robusto
            return Jwts.builder()
                    .subject(usuario.getEmail())
                    .claim("roles", List.of("ROLE_" + usuario.getRole().name())) // "roles" no plural
                    .claim("type", expirationTime == refreshExpirationTime ? "refresh" : "access")
                    .issuedAt(new Date())
                    .expiration(new Date(System.currentTimeMillis() + expirationTime)) // 1 hora
                    .signWith(key, Jwts.SIG.HS256) // Especificando o algoritmo explicitamente
                    .compact();
        } catch (Exception e) {
            throw new DadosInvalidosException("Falha ao gerar token JWT");
        }


    }


    public List<String> extractRoles(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8))) // Novo método
                .build()
                .parseSignedClaims(token) // Novo método (substitui parseClaimsJws)
                .getPayload(); // Novo método (substitui getBody)

        return claims.get("roles", List.class); // Extrai a lista de roles
    }




    public Claims extractClaims(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)))
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.warn("Token expirado: {}", token);
            throw new ResourceNotFoundException("Token expirado");
        } catch (MalformedJwtException e) {
            log.warn("Token malformado: {}", token);
            throw new ResourceNotFoundException("Token inválido");
        } catch (JwtException e) {
            log.error("Erro ao processar token: {}", token, e);
            throw new ResourceNotFoundException("Erro ao processar token");
        }}

    // Extrai o email do usuário do token JWT
    public String extrairEmailToken(String token) {
        log.info("   token22: {} {}", token);
        // Obtém o assunto (nome de usuário) das claims do token
        return extractClaims(token).getSubject();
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