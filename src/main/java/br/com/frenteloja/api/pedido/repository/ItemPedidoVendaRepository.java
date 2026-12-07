package br.com.frenteloja.api.pedido.repository;

import br.com.frenteloja.api.pedido.entity.ItemPedidoVenda;
import br.com.frenteloja.api.pedido.entity.ItemPedidoVendaId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemPedidoVendaRepository extends JpaRepository<ItemPedidoVenda, ItemPedidoVendaId> {
}