package br.com.raizesdonordeste.pedidos.api.dto;

import java.time.Instant;
import java.util.Map;

public record ErroResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> campos
) {
    public static ErroResponse of(
            int status,
            String error,
            String message,
            String path,
            Map<String, String> campos
    ) {
        return new ErroResponse(Instant.now(), status, error, message, path, campos);
    }
}