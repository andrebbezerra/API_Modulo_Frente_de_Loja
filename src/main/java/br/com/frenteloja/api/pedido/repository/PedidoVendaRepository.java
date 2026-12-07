package br.com.frenteloja.api.pedido.repository;

import br.com.frenteloja.api.pedido.entity.PedidoVenda;
import br.com.frenteloja.api.pedido.entity.PedidoVendaId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoVendaRepository extends JpaRepository<PedidoVenda, PedidoVendaId> {
}
