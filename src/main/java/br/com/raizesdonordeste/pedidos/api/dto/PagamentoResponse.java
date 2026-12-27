package br.com.raizesdonordeste.pedidos.api.dto;

import br.com.raizesdonordeste.pedidos.infrastructure.gateway.ProcessamentoPagamento.ResultadoPagamento;
import br.com.raizesdonordeste.pedidos.infrastructure.gateway.ProcessamentoPagamento.StatusPagamento;
import java.math.BigDecimal;

public record PagamentoResponse(
        Long pedidoId,
        BigDecimal valor,
        StatusPagamento status,
        String referenciaTransacao,
        String mensagem
) {
    public static PagamentoResponse de(Long pedidoId, BigDecimal valor, ResultadoPagamento resultado) {
        return new PagamentoResponse(
                pedidoId,
                valor,
                resultado.status(),
                resultado.referenciaTransacao(),
                resultado.mensagem()
        );
    }
}