package br.com.raizesdonordeste.pedidos.api.dto;

import br.com.raizesdonordeste.pedidos.infrastructure.gateway.ProcessamentoPagamento.MetodoPagamento;
import jakarta.validation.constraints.NotNull;

public record PagamentoRequest(
        @NotNull(message = "O método de pagamento é obrigatório.")
        MetodoPagamento metodo,
        boolean simularRecusa
) {}