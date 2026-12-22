package br.com.raizesdonordeste.pedidos.domain.entity;

import br.com.raizesdonordeste.pedidos.domain.enums.CanalPedido;
import br.com.raizesdonordeste.pedidos.domain.enums.StatusPedido;
import br.com.raizesdonordeste.pedidos.domain.exception.RegraNegocioException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_cliente", nullable = false, length = 120)
    private String nomeCliente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CanalPedido canal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusPedido status;

    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    protected Pedido() {
    }

    public Pedido(String nomeCliente, CanalPedido canal) {
        if (nomeCliente == null || nomeCliente.isBlank()) {
            throw new RegraNegocioException("O nome do cliente é obrigatório.");
        }
        if (canal == null) {
            throw new RegraNegocioException("O canal do pedido é obrigatório.");
        }
        this.nomeCliente = nomeCliente.trim();
        this.canal = canal;
        this.status = StatusPedido.CRIADO;
        this.criadoEm = Instant.now();
        this.valorTotal = BigDecimal.ZERO;
    }

    public void adicionarItem(ItemPedido item) {
        if (item == null) {
            throw new RegraNegocioException("O item do pedido não pode ser nulo.");
        }
        if (this.status != StatusPedido.CRIADO) {
            throw new RegraNegocioException("Não é possível adicionar itens a um pedido com status " + this.status + ".");
        }
        item.vincularPedido(this);
        this.itens.add(item);
        recalcularTotal();
    }

    public void atualizarStatus(StatusPedido novoStatus) {
        if (!this.status.permiteTrocarStatusPara(novoStatus)) {
            throw new RegraNegocioException(
                "Transição de status inválida: de " + this.status + " para " + novoStatus + "."
        );
    }
    this.status = novoStatus;
}

    private void recalcularTotal() {
        this.valorTotal = itens.stream()
                .map(ItemPedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public CanalPedido getCanal() {
        return canal;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }
}