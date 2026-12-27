package br.com.raizesdonordeste.pedidos.infrastructure.gateway;

import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ProcessamentoPagamentoMock implements ProcessamentoPagamento {

    @Override
    public ResultadoPagamento autorizar(SolicitacaoPagamento solicitacao) {
        if (solicitacao == null || solicitacao.valor() == null || solicitacao.valor().compareTo(BigDecimal.ZERO) <= 0) {
            return new ResultadoPagamento(
                    StatusPagamento.RECUSADO,
                    null,
                    "Valor do pagamento inválido para autorização."
            );
        }

        if (solicitacao.simularRecusa()) {
            return new ResultadoPagamento(
                    StatusPagamento.RECUSADO,
                    null,
                    "Pagamento recusado para " + solicitacao.metodo() + "."
            );
        }

        String referencia = "MOCK-" + solicitacao.metodo().name() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new ResultadoPagamento(
                StatusPagamento.APROVADO,
                referencia,
                "Pagamento aprovado via mock (" + solicitacao.metodo() + ")."
        );
    }
}