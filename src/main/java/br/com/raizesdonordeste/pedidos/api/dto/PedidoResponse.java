package br.com.raizesdonordeste.pedidos.api.dto;

import br.com.raizesdonordeste.pedidos.domain.entity.Pedido;
import br.com.raizesdonordeste.pedidos.domain.enums.CanalPedido;
import br.com.raizesdonordeste.pedidos.domain.enums.StatusPedido;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PedidoResponse(
        Long id,
        String nomeCliente,
        CanalPedido canal,
        StatusPedido status,
        BigDecimal valorTotal,
        Instant criadoEm,
        List<ItemPedidoResponse> itens
) {
    public static PedidoResponse de(Pedido pedido) {
        List<ItemPedidoResponse> itensDto = pedido.getItens().stream()
                .map(ItemPedidoResponse::de)
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getNomeCliente(),
                pedido.getCanal(),
                pedido.getStatus(),
                pedido.getValorTotal(),
                pedido.getCriadoEm(),
                itensDto
        );
    }
}