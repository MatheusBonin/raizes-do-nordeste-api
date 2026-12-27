package br.com.raizesdonordeste.pedidos.infrastructure.gateway;

import java.math.BigDecimal;

public interface ProcessamentoPagamento {

    ResultadoPagamento autorizar(SolicitacaoPagamento solicitacao);

    enum MetodoPagamento {
        PIX,
        CARTAO_CREDITO,
        DINHEIRO
    }

    enum StatusPagamento {
        APROVADO,
        RECUSADO
    }

    record SolicitacaoPagamento(
            Long pedidoId,
            BigDecimal valor,
            MetodoPagamento metodo,
            boolean simularRecusa
    ) {}

    record ResultadoPagamento(
            StatusPagamento status,
            String referenciaTransacao,
            String mensagem
    ) {
        public boolean aprovado() {
            return status == StatusPagamento.APROVADO;
        }
    }
}