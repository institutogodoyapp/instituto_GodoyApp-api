package com.alangodoy.studioApp.controller.authController;

import com.alangodoy.studioApp.business.auth.UsuarioService;
import com.alangodoy.studioApp.business.auth.dto.in.EnderecoRequestDTO;
import com.alangodoy.studioApp.business.auth.dto.in.MudancaSenhaRequest;
import com.alangodoy.studioApp.business.auth.dto.in.UsuarioRequestDTO;
import com.alangodoy.studioApp.business.auth.dto.out.EnderecoResponseDTO;
import com.alangodoy.studioApp.business.auth.dto.out.UsuarioResponseDTO;
import com.alangodoy.studioApp.infrastructure.infraAuth.entity.Usuario;
import com.alangodoy.studioApp.infrastructure.infraAuth.repository.UsuarioRepository;
import com.alangodoy.studioApp.infrastructure.security.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/usuario")
@RequiredArgsConstructor
@Slf4j
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;
    private final UserDetailsService userDetailsService;

    private static final String BEARER_PREFIX = "Bearer ";

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> salvaUsuario(@RequestBody UsuarioRequestDTO usuarioDTO){
          return ResponseEntity.ok(usuarioService.salvaUsuario(usuarioDTO));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody UsuarioRequestDTO usuarioDTO) {
        log.info("Tentativa de login para email: {}", usuarioDTO.getEmail());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(usuarioDTO.getEmail(), usuarioDTO.getSenha())
        );
        log.info("Tentativa de login para email: {}", authentication.getPrincipal());

        // Busca o usuário completo no banco
        Usuario usuario = usuarioRepository.findByEmail(usuarioDTO.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        // Gera ambos os tokens
        String accessToken = jwtUtil.generateToken(usuario);
        String refreshToken = jwtUtil.generateRefreshToken(usuario);

        // Retorna ambos os tokens
        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", BEARER_PREFIX + accessToken);
        tokens.put("refreshToken", BEARER_PREFIX + refreshToken);

        return ResponseEntity.ok(tokens);
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authorizationHeader) {

            // 1. Verifica se o header existe
            if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            // 2. Extrai o token
            String token = authorizationHeader.substring(7);

            // 3. Apenas log para auditoria (opcional)
            try {
                String username = jwtUtil.extrairEmailToken(token);
                log.info("Usuário fez logout: {}", username);
            } catch (Exception e) {
                log.info("Logout com token inválido/expirado");
            }

            // 4. Retorna sucesso - a invalidação real é feita pelo frontend
            return ResponseEntity.ok().build();

    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refreshToken(@RequestHeader("Authorization") String authorizationHeader) {
        log.info("🔍 === REFRESH TOKEN DEBUG ===");
        log.info("Authorization Header: {}", authorizationHeader);

        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            log.info("❌ Header Authorization inválido ou ausente");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String refreshToken = authorizationHeader.substring(7);
        log.info("Refresh Token (limpo): {}", refreshToken);

        try {
            // DEBUG: Verifique o token
            String tokenType = jwtUtil.getTokenType(refreshToken);
            String username = jwtUtil.extrairEmailToken(refreshToken);
            boolean isRefresh = jwtUtil.isRefreshToken(refreshToken);

            log.info("🔍 Token Type: {}", tokenType);
            log.info("🔍 Username: {}", username);
            log.info("🔍 Is Refresh Token: {}", isRefresh);
            log.info("🔍 Token expirado: {}", jwtUtil.isTokenExpired(refreshToken));

            if (!isRefresh) {
                log.info("❌ Token não é do tipo refresh");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            log.info("✅ Token é válido - processando...");

            // Tenta carregar o usuário
            userDetailsService.loadUserByUsername(username);

            if (jwtUtil.validateToken(refreshToken, username)) {
                Usuario usuario = usuarioRepository.findByEmail(username)
                        .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

                // GERA NOVO PAR DE TOKENS
                String newAccessToken = jwtUtil.generateToken(usuario);
                String newRefreshToken = jwtUtil.generateRefreshToken(usuario);

                log.info("✅ Novos tokens gerados com sucesso");

                return ResponseEntity.ok(Map.of(
                        "accessToken", BEARER_PREFIX + newAccessToken,
                        "refreshToken", BEARER_PREFIX + newRefreshToken
                ));
            } else {
                log.info("❌ Token inválido na validação final");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        } catch (Exception e) {
            log.info("❌ Exceção durante refresh: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PutMapping("/mudar-senha")
    public ResponseEntity<String> mudarSenha(@Valid @RequestBody MudancaSenhaRequest mudancaSenhaDTO) {
        usuarioService.mudarSenha(mudancaSenhaDTO);
        return ResponseEntity.ok("Senha alterada com sucesso");
    }


    @GetMapping("/buscar-por-email")
    public ResponseEntity<UsuarioResponseDTO> buscaUsuarioPorEmail(@RequestParam("email") String email){

        return ResponseEntity.ok(usuarioService.buscarUsuarioPorEmail(email));
    }

    @DeleteMapping("/{email}")
    public ResponseEntity<Void> deletaUsuarioPorEmail(@PathVariable String email){
        usuarioService.deletaUsuarioPorEmail(email);
        return ResponseEntity.ok().build();
    }

    @PutMapping
    public ResponseEntity<UsuarioResponseDTO> atualizaDadosUsuario(@RequestBody UsuarioRequestDTO dto,
                                                                  @RequestHeader("Authorization") String token){
        return ResponseEntity.ok(usuarioService.atualizaDadosUsuario(token, dto));
    }


    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

}
