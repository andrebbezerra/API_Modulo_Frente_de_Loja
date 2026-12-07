package br.com.frenteloja.api.pedido.event;

import br.com.frenteloja.api.pedido.entity.PedidoVenda;

/**
 * Evento de domínio do pedido (mesmo molde do ClienteEvent).
 *
 * Como a PK é composta, o evento carrega as 4 partes em vez de um único "codigo".
 * Quem escuta (auditoria, e-mail, integração com a loja) usa chave() para logar.
 */
public record PedidoVendaEvent(Tipo tipo, Integer empresa, Integer filial, String tipoPedido, Long pedido) {

    public enum Tipo {
        CRIADO, ATUALIZADO, EXCLUIDO
    }

    public static PedidoVendaEvent de(Tipo tipo, PedidoVenda pv) {
        return new PedidoVendaEvent(tipo, pv.getEmpresa(), pv.getFilial(), pv.getTipo(), pv.getPedido());
    }

    /** Representação legível da PK composta: "1/1/PED/500". */
    public String chave() {
        return empresa + "/" + filial + "/" + tipoPedido + "/" + pedido;
    }
}
