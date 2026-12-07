package br.com.frenteloja.api.pedido.mapper;

import br.com.frenteloja.api.cliente.entity.Cliente;
import br.com.frenteloja.api.pedido.dto.PedidoVendaCreateRequest;
import br.com.frenteloja.api.pedido.dto.PedidoVendaResponse;
import br.com.frenteloja.api.pedido.dto.PedidoVendaUpdateRequest;
import br.com.frenteloja.api.pedido.entity.PedidoVenda;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Converte DTO <-> Entidade manualmente (didático e sem mágica).
 * Em projetos maiores, MapStruct gera isso automaticamente.
 *
 * Aqui também ficam os PADRÕES das colunas NOT NULL: como o Hibernate envia NULL para
 * campo nulo (não usa o DEFAULT do banco), preenchemos os valores que o banco usaria.
 * Os numeric que não aparecem nos DTOs (tot_merc, tot_ipi, qtdit, flag, frete_web...)
 * já nascem ZERO pelos inicializadores de campo da própria entidade.
 *
 * Diferença em relação ao ClienteMapper: o cliente é um relacionamento obrigatório
 * (@ManyToOne), então o Service carrega o Cliente (e devolve 404 se não existir)
 * e passa a entidade pronta para cá.
 */
@Component
public class PedidoVendaMapper {

    public PedidoVenda toEntity(PedidoVendaCreateRequest r, Cliente cliente) {
        PedidoVenda pv = new PedidoVenda();

        // chave composta (informada pelo cliente da API, não gerada)
        pv.setEmpresa(r.empresa());
        pv.setFilial(r.filial());
        pv.setTipo(r.tipo().trim());
        pv.setPedido(r.pedido());

        pv.setCliente(cliente);

        // dados comerciais (nulo = DEFAULT do banco)
        pv.setData(r.data() != null ? r.data() : LocalDate.now());
        pv.setLocalSaida(valorOu(r.localSaida(), 0));
        pv.setVendedor(valorOu(r.vendedor(), 0));
        pv.setEntrada(valorOu(r.entrada()));
        pv.setDesconto(valorOu(r.desconto()));
        pv.setFrete(valorOu(r.frete()));

        // padrões equivalentes aos DEFAULTs do banco
        pv.setBloqueado("S");
        pv.setFechado("N");
        pv.setReposicao("N");
        pv.setIndiedest("1");
        pv.setIndFinal("0");
        pv.setFreteNfe(Boolean.FALSE);
        pv.setGeraBoleto("N");
        pv.setGeraBordero("N");
        pv.setDataAlt(OffsetDateTime.now());
        pv.setDtInclusao(OffsetDateTime.now());
        return pv;
    }

    /** Aplica os dados na entidade JÁ carregada; o JPA detecta a mudança (dirty checking) e faz o UPDATE. */
    public void atualizar(PedidoVenda pv, PedidoVendaUpdateRequest r) {
        if (r.data() != null) pv.setData(r.data());
        if (r.localSaida() != null) pv.setLocalSaida(r.localSaida());
        if (r.vendedor() != null) pv.setVendedor(r.vendedor());
        if (r.entrada() != null) pv.setEntrada(r.entrada());
        if (r.desconto() != null) pv.setDesconto(r.desconto());
        if (r.frete() != null) pv.setFrete(r.frete());
        if (r.montagem() != null) pv.setMontagem(r.montagem());

        // data_alt = data da última alteração (o DEFAULT now() do banco não vale no UPDATE)
        pv.setDataAlt(OffsetDateTime.now());
    }

    public PedidoVendaResponse toResponse(PedidoVenda pv) {
        return new PedidoVendaResponse(
                pv.getEmpresa(), pv.getFilial(), pv.getTipo(), pv.getPedido(),
                // getCodCliente() é o @Id: o Hibernate lê da proxy sem ir ao banco (não dispara o LAZY)
                pv.getCliente() != null ? pv.getCliente().getCodCliente() : null,
                pv.getData(), pv.getLocalSaida(), pv.getVendedor(),
                pv.getEntrada(), pv.getDesconto(), pv.getFrete(), pv.getMontagem(),
                pv.getTotMerc(), pv.getTotIpi(), pv.getTotIcms(), pv.getTotIcmsSt(), pv.getVlrDiversos(),
                pv.getBloqueado(), pv.getFechado(),
                pv.getDataAlt(), pv.getDtInclusao());
    }

    private static Integer valorOu(Integer valor, int padrao) {
        return valor != null ? valor : padrao;
    }

    private static BigDecimal valorOu(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}
