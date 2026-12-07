package br.com.frenteloja.api.pedido.mapper;

import br.com.frenteloja.api.pedido.dto.ItemPedidoVendaCreateRequest;
import br.com.frenteloja.api.pedido.dto.ItemPedidoVendaResponse;
import br.com.frenteloja.api.pedido.dto.ItemPedidoVendaUpdateRequest;
import br.com.frenteloja.api.pedido.entity.ItemPedidoVenda;
import br.com.frenteloja.api.pedido.entity.PedidoVenda;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ItemPedidoVendaMapper {

    public ItemPedidoVenda toEntity(ItemPedidoVendaCreateRequest r, PedidoVenda pedidoVenda) {
        ItemPedidoVenda item = new ItemPedidoVenda();

        item.setEmpresa(r.empresa());
        item.setFilial(r.filial());
        item.setTipo(r.tipo().trim());
        item.setPedido(r.pedido());
        item.setItem(r.item());
        item.setPedidoVenda(pedidoVenda);
        item.setProduto(r.produto());
        item.setQtd(r.qtd());
        item.setDesct(valorOu(r.desct()));
        item.setVlrunit(r.vlrunit());
        item.setAliqIpi(valorOu(r.aliqIpi()));
        item.setVendedor(valorOu(r.vendedor(), 0));
        item.setValorMont(valorOu(r.valorMont()));
        item.setCfop(valorOu(r.cfop(), 0));
        item.setQtdeRef(valorOu(r.qtdeRef()));
        item.setPlanoRef(valorOu(r.planoRef(), 0));
        item.setTipoRef(valorOu(r.tipoRef(), 0));
        item.setVlrRef(valorOu(r.vlrRef()));
        item.setQtdeGarantia(valorOu(r.qtdeGarantia()));
        item.setPlanoGar(valorOu(r.planoGar(), 0));
        item.setVlrGarantia(valorOu(r.vlrGarantia()));
        item.setTipoEntrega(r.tipoEntrega() != null ? r.tipoEntrega() : " ");
        item.setSkuKit(valorOu(r.skuKit(), 0));
        return item;
    }

    public void atualizar(ItemPedidoVenda item, ItemPedidoVendaUpdateRequest r) {
        if (r.produto() != null) item.setProduto(r.produto());
        if (r.qtd() != null) item.setQtd(r.qtd());
        if (r.desct() != null) item.setDesct(r.desct());
        if (r.vlrunit() != null) item.setVlrunit(r.vlrunit());
        if (r.aliqIpi() != null) item.setAliqIpi(r.aliqIpi());
        if (r.vendedor() != null) item.setVendedor(r.vendedor());
        if (r.valorMont() != null) item.setValorMont(r.valorMont());
        if (r.cfop() != null) item.setCfop(r.cfop());
        if (r.qtdeRef() != null) item.setQtdeRef(r.qtdeRef());
        if (r.planoRef() != null) item.setPlanoRef(r.planoRef());
        if (r.tipoRef() != null) item.setTipoRef(r.tipoRef());
        if (r.vlrRef() != null) item.setVlrRef(r.vlrRef());
        if (r.qtdeGarantia() != null) item.setQtdeGarantia(r.qtdeGarantia());
        if (r.planoGar() != null) item.setPlanoGar(r.planoGar());
        if (r.vlrGarantia() != null) item.setVlrGarantia(r.vlrGarantia());
        if (r.tipoEntrega() != null) item.setTipoEntrega(r.tipoEntrega());
        if (r.skuKit() != null) item.setSkuKit(r.skuKit());
    }

    public ItemPedidoVendaResponse toResponse(ItemPedidoVenda item) {
        return new ItemPedidoVendaResponse(
                item.getEmpresa(), item.getFilial(), item.getTipo(), item.getPedido(), item.getItem(),
                item.getProduto(), item.getQtd(), item.getDesct(), item.getVlrunit(), item.getTotven(),
                item.getAliqIpi(), item.getValorIpi(), item.getVendedor(), item.getValorMont(), item.getCfop(),
                item.getQtdeRef(), item.getPlanoRef(), item.getTipoRef(), item.getVlrRef(),
                item.getQtdeGarantia(), item.getPlanoGar(), item.getVlrGarantia(), item.getTipoEntrega(),
                item.getSkuKit());
    }

    private static Integer valorOu(Integer valor, int padrao) {
        return valor != null ? valor : padrao;
    }

    private static BigDecimal valorOu(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}
