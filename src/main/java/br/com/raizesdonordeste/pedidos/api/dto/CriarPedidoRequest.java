package br.com.raizesdonordeste.pedidos.api.dto;

import br.com.raizesdonordeste.pedidos.domain.enums.CanalPedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CriarPedidoRequest(
        @NotBlank(message = "O nome do cliente é obrigatório.")
        String nomeCliente,

        @NotNull(message = "O canal do pedido é obrigatório.")
        CanalPedido canal,

        @NotEmpty(message = "Informe ao menos um item no pedido.")
        @Valid
        List<ItemPedidoRequest> itens) {}