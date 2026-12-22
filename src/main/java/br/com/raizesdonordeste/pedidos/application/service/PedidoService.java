package br.com.raizesdonordeste.pedidos.application.service;

import br.com.raizesdonordeste.pedidos.domain.entity.ItemPedido;
import br.com.raizesdonordeste.pedidos.domain.entity.Pedido;
import br.com.raizesdonordeste.pedidos.domain.enums.CanalPedido;
import br.com.raizesdonordeste.pedidos.domain.enums.StatusPedido;
import br.com.raizesdonordeste.pedidos.domain.exception.RegraNegocioException;
import br.com.raizesdonordeste.pedidos.infrastructure.persistence.PedidoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public Pedido criarPedido(String nomeCliente, CanalPedido canal, List<ItemPedido> itens) {
        Pedido pedido = new Pedido(nomeCliente, canal);
        if (itens != null) {
            for (ItemPedido item : itens) {
                pedido.adicionarItem(item);
            }
        }
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido adicionarItem(Long pedidoId, String nomeProduto, Integer quantidade, BigDecimal precoUnitario) {
        Pedido pedido = buscarPorId(pedidoId);
        pedido.adicionarItem(new ItemPedido(nomeProduto, quantidade, precoUnitario));
        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido atualizarStatus(Long pedidoId, StatusPedido novoStatus) {
        Pedido pedido = buscarPorId(pedidoId);
        pedido.atualizarStatus(novoStatus);
        return pedidoRepository.save(pedido);
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorId(Long pedidoId) {
        return pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RegraNegocioException("Pedido não encontrado: " + pedidoId));
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPedidos(StatusPedido status) {
        if (status != null) {
            return pedidoRepository.findByStatus(status);
        }
        return pedidoRepository.findAll();
    }
}