package com.alangodoy.studioApp.infrastructure.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ---------------------------
    // 409 - Conflito (CPF duplicado, etc.)
    // ---------------------------
    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(
            ConflitException ex, HttpServletRequest request) {

        return buildResponse(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    // ---------------------------
    // 400 - Dados inválidos (Bean Validation)
    // ---------------------------
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        String message = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                message,
                request.getRequestURI()
        );
    }

    // ---------------------------
    // 400 - Exceções de regra de negócio
    // ---------------------------
    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<Map<String, Object>> handleBusiness(
            DadosInvalidosException ex, HttpServletRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    // ---------------------------
    // 404 - Recurso não encontrado
    // ---------------------------
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI()
        );
    }

    // ---------------------------
    // 401 - Login inválido / token inválido
    // ---------------------------
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request) {

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                "Credenciais inválidas",
                request.getRequestURI()
        );
    }

    // ---------------------------
    // 403 - Sem permissão
    // ---------------------------
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "Acesso negado",
                request.getRequestURI()
        );
    }

    // ---------------------------
    // 409 - Conflitos do Banco / JPA
    // ---------------------------
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDatabase(
            DataIntegrityViolationException ex, HttpServletRequest request) {

        String msg = "Violação de integridade do banco de dados";

        return buildResponse(
                HttpStatus.CONFLICT,
                msg,
                request.getRequestURI()
        );
    }

    // ---------------------------
    // 500 - Erro não tratado
    // ---------------------------
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(
            Exception ex, HttpServletRequest request) {

        ex.printStackTrace(); // opcional, mas útil no dev

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno no servidor",
                request.getRequestURI()
        );
    }

    @ExceptionHandler(HorarioIndisponivelException.class)
    public ResponseEntity<Map<String, Object>> handleHorarioIndisponivel(
            HorarioIndisponivelException ex, HttpServletRequest request) {

        return buildResponse(
                HttpStatus.CONFLICT, // ou HttpStatus.BAD_REQUEST, se preferir
                ex.getMessage(),
                request.getRequestURI()
        );
    }
    // ---------------------------
    // MÉTODO PADRÃO DE RESPOSTA
    // ---------------------------
    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status, String message, String path) {

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.put("path", path);

        return ResponseEntity.status(status).body(body);
    }
}
