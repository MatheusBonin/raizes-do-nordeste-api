package br.com.raizesdonordeste.pedidos.application.service;

import br.com.raizesdonordeste.pedidos.domain.entity.ItemPedido;
import br.com.raizesdonordeste.pedidos.domain.entity.Pedido;
import br.com.raizesdonordeste.pedidos.api.dto.PedidoResponse;
import br.com.raizesdonordeste.pedidos.domain.enums.CanalPedido;
import br.com.raizesdonordeste.pedidos.domain.enums.StatusPedido;
import br.com.raizesdonordeste.pedidos.domain.exception.RegraNegocioException;
import br.com.raizesdonordeste.pedidos.infrastructure.gateway.ProcessamentoPagamento;
import br.com.raizesdonordeste.pedidos.infrastructure.gateway.ProcessamentoPagamento.MetodoPagamento;
import br.com.raizesdonordeste.pedidos.infrastructure.gateway.ProcessamentoPagamento.ResultadoPagamento;
import br.com.raizesdonordeste.pedidos.infrastructure.gateway.ProcessamentoPagamento.SolicitacaoPagamento;
import br.com.raizesdonordeste.pedidos.infrastructure.persistence.PedidoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProcessamentoPagamento processamentoPagamento;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ProcessamentoPagamento processamentoPagamento
    ) {
        this.pedidoRepository = pedidoRepository;
        this.processamentoPagamento = processamentoPagamento;
    }

    @Transactional
    public Pedido criarPedido(String nomeCliente, CanalPedido canal, List<ItemPedido> itens) {
        Pedido pedido = new Pedido(nomeCliente, canal);
        if (itens != null) {
            for (ItemPedido item : itens) {
                pedido.adicionarItem(item);
            }
        }
        Pedido salvo = pedidoRepository.save(pedido);
        Hibernate.initialize(salvo.getItens());
        return salvo;
    }

    @Transactional
    public Pedido adicionarItem(Long pedidoId, String nomeProduto, Integer quantidade, BigDecimal precoUnitario) {
        Pedido pedido = buscarEntidadePorId(pedidoId);
        pedido.adicionarItem(new ItemPedido(nomeProduto, quantidade, precoUnitario));
        Pedido salvo = pedidoRepository.save(pedido);
        Hibernate.initialize(salvo.getItens());
        return salvo;
    }

    @Transactional
    public Pedido atualizarStatus(Long pedidoId, StatusPedido novoStatus) {
        Pedido pedido = buscarEntidadePorId(pedidoId);
        pedido.atualizarStatus(novoStatus);
        Pedido salvo = pedidoRepository.save(pedido);
        Hibernate.initialize(salvo.getItens());
        return salvo;
    }

    @Transactional
    public ResultadoPagamento processarPagamento(
            Long pedidoId,
            MetodoPagamento metodo,
            boolean simularRecusa
    ) {
        Pedido pedido = buscarEntidadePorId(pedidoId);

        if (pedido.getStatus() != StatusPedido.CRIADO) {
            throw new RegraNegocioException(
                    "Pagamento só pode ser processado para pedidos com status CRIADO."
            );
        }

        SolicitacaoPagamento solicitacao = new SolicitacaoPagamento(
                pedido.getId(),
                pedido.getValorTotal(),
                metodo,
                simularRecusa
        );

        ResultadoPagamento resultado = processamentoPagamento.autorizar(solicitacao);
        if (!resultado.aprovado()) {
            throw new RegraNegocioException(resultado.mensagem());
        }

        pedido.atualizarStatus(StatusPedido.CONFIRMADO);
        Pedido salvo = pedidoRepository.save(pedido);
        Hibernate.initialize(salvo.getItens());
        return resultado;
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorId(Long pedidoId) {
        Pedido pedido = buscarEntidadePorId(pedidoId);
        Hibernate.initialize(pedido.getItens());
        return pedido;
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPedidos(StatusPedido status) {
        List<Pedido> pedidos = status != null
                ? pedidoRepository.findByStatus(status)
                : pedidoRepository.findAll();
        pedidos.forEach(p -> Hibernate.initialize(p.getItens()));
        return pedidos;
    }

    private Pedido buscarEntidadePorId(Long pedidoId) {
        return pedidoRepository.findWithItensById(pedidoId)
                .orElseThrow(() -> new RegraNegocioException("Pedido não encontrado: " + pedidoId));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(StatusPedido status, CanalPedido canal) {
    List<Pedido> pedidos;

        if (status != null && canal != null) {
            pedidos = pedidoRepository.findByStatusAndCanal(status, canal);
            } else if (status != null) {
                pedidos = pedidoRepository.findByStatus(status);
            } else if (canal != null) {
                pedidos = pedidoRepository.findByCanal(canal);
            } else {
                pedidos = pedidoRepository.findAll();
            }

        pedidos.forEach(p -> Hibernate.initialize(p.getItens()));
        return pedidos.stream()
            .map(PedidoResponse::de)
            .toList();
    }
}