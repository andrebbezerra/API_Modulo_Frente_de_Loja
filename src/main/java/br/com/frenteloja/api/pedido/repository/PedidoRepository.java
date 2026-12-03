package br.com.frenteloja.api.pedido.repository;

import br.com.frenteloja.api.pedido.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
}
