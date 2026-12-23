package br.com.raizesdonordeste.pedidos.api.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import br.com.raizesdonordeste.pedidos.api.dto.ErroResponse;
import br.com.raizesdonordeste.pedidos.domain.exception.RegraNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> handleRegraNegocio(
            RegraNegocioException ex,
            HttpServletRequest request
    ) {
        log.warn("Regra de negócio violada em {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());

        HttpStatus status = HttpStatus.UNPROCESSABLE_ENTITY;
        ErroResponse body = ErroResponse.of(
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> handleValidacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }

        HttpStatus status = HttpStatus.BAD_REQUEST;
        ErroResponse body = ErroResponse.of(
                status.value(),
                status.getReasonPhrase(),
                "Erro de validação nos dados enviados.",
                request.getRequestURI(),
                campos
        );
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> handleGenerico(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Erro interno inesperado em {} {}", request.getMethod(), request.getRequestURI(), ex);

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ErroResponse body = ErroResponse.of(
                status.value(),
                status.getReasonPhrase(),
                "Ocorreu um erro interno inesperado.",
                request.getRequestURI(),
                null
        );
        return ResponseEntity.status(status).body(body);
    }
}