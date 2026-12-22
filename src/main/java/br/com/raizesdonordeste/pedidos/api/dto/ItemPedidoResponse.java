package br.com.raizesdonordeste.pedidos.api.dto;

import br.com.raizesdonordeste.pedidos.domain.entity.ItemPedido;
import java.math.BigDecimal;

public record ItemPedidoResponse(
        Long id,
        String nomeProduto,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal
) {
    public static ItemPedidoResponse de(ItemPedido item) {
        return new ItemPedidoResponse(
                item.getId(),
                item.getNomeProduto(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                item.calcularSubtotal()
        );
    }
}