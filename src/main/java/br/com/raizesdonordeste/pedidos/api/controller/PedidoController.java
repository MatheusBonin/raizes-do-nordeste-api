package br.com.raizesdonordeste.pedidos.api.controller;

import br.com.raizesdonordeste.pedidos.api.dto.AtualizarStatusPedidoRequest;
import br.com.raizesdonordeste.pedidos.api.dto.CriarPedidoRequest;
import br.com.raizesdonordeste.pedidos.api.dto.ItemPedidoRequest;
import br.com.raizesdonordeste.pedidos.api.dto.PagamentoRequest;
import br.com.raizesdonordeste.pedidos.api.dto.PagamentoResponse;
import br.com.raizesdonordeste.pedidos.api.dto.PedidoResponse;
import br.com.raizesdonordeste.pedidos.application.service.PedidoService;
import br.com.raizesdonordeste.pedidos.domain.entity.ItemPedido;
import br.com.raizesdonordeste.pedidos.domain.entity.Pedido;
import br.com.raizesdonordeste.pedidos.domain.enums.StatusPedido;
import br.com.raizesdonordeste.pedidos.domain.enums.CanalPedido;
import br.com.raizesdonordeste.pedidos.infrastructure.gateway.ProcessamentoPagamento.ResultadoPagamento;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos", description = "Consulta, atualização de status e pagamento de pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody CriarPedidoRequest request) {
        List<ItemPedido> itens = request.itens().stream()
                .map(item -> new ItemPedido(item.nomeProduto(), item.quantidade(), item.precoUnitario()))
                .toList();

        Pedido pedido = pedidoService.criarPedido(request.nomeCliente(), request.canal(), itens);
        URI location = URI.create("/pedidos/" + pedido.getId());
        return ResponseEntity.created(location).body(PedidoResponse.de(pedido));
    }
    
    @Operation(summary = "Listar pedidos com filtros de status e/ou canal")
    @GetMapping
    public ResponseEntity<List<PedidoResponse>> listar(
        @RequestParam(required = false) StatusPedido status,
        @RequestParam(required = false) CanalPedido canal) {
        return ResponseEntity.ok(pedidoService.listar(status, canal));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable Long id) {
        Pedido pedido = pedidoService.buscarPorId(id);
        return ResponseEntity.ok(PedidoResponse.de(pedido));
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<PedidoResponse> adicionarItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemPedidoRequest request
    ) {
        Pedido pedido = pedidoService.adicionarItem(
                id,
                request.nomeProduto(),
                request.quantidade(),
                request.precoUnitario()
        );
        return ResponseEntity.ok(PedidoResponse.de(pedido));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PedidoResponse> atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusPedidoRequest request
    ) {
        Pedido pedido = pedidoService.atualizarStatus(id, request.status());
        return ResponseEntity.ok(PedidoResponse.de(pedido));
    }

    @PostMapping("/{id}/pagamento")
    public ResponseEntity<PagamentoResponse> processarPagamento(
            @PathVariable Long id,
            @Valid @RequestBody PagamentoRequest request
    ) {
        Pedido pedido = pedidoService.buscarPorId(id);
        ResultadoPagamento resultado = pedidoService.processarPagamento(
                id,
                request.metodo(),
                request.simularRecusa()
        );
        PagamentoResponse resposta = PagamentoResponse.de(
                pedido.getId(),
                pedido.getValorTotal(),
                resultado
        );
        return ResponseEntity.ok(resposta);
    }
}