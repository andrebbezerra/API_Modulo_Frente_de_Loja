package br.com.frenteloja.api.pedido.event;

import br.com.frenteloja.api.pedido.entity.ItemPedidoVenda;

/** Evento de domínio do item, identificado pela chave composta completa. */
public record ItemPedidoVendaEvent(Tipo tipo, Integer empresa, Integer filial, String tipoPedido,
                                   Long pedido, Integer item) {

    public enum Tipo {
        CRIADO, ATUALIZADO, EXCLUIDO
    }

    public static ItemPedidoVendaEvent de(Tipo tipo, ItemPedidoVenda item) {
        return new ItemPedidoVendaEvent(tipo, item.getEmpresa(), item.getFilial(), item.getTipo(),
                item.getPedido(), item.getItem());
    }

    public String chave() {
        return empresa + "/" + filial + "/" + tipoPedido + "/" + pedido + "/" + item;
    }
}