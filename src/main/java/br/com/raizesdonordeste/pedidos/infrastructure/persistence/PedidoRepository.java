package br.com.raizesdonordeste.pedidos.infrastructure.persistence;

import br.com.raizesdonordeste.pedidos.domain.entity.Pedido;
import br.com.raizesdonordeste.pedidos.domain.enums.StatusPedido;
import br.com.raizesdonordeste.pedidos.domain.enums.CanalPedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = "itens")
    Optional<Pedido> findWithItensById(Long id);

    @EntityGraph(attributePaths = "itens")
    List<Pedido> findByStatus(StatusPedido status);

    @EntityGraph(attributePaths = "itens")
    List<Pedido> findByCanal(CanalPedido canal);

    @EntityGraph(attributePaths = "itens")
    List<Pedido> findByStatusAndCanal(StatusPedido status, CanalPedido canal);
}