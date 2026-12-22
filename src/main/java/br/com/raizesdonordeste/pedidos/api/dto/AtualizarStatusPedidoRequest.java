package br.com.raizesdonordeste.pedidos.api.dto;

import br.com.raizesdonordeste.pedidos.domain.enums.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusPedidoRequest(
        @NotNull(message = "O novo status é obrigatório.")
        StatusPedido status
) {
}