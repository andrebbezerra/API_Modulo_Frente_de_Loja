package br.com.frenteloja.api.cliente.mapper;

import br.com.frenteloja.api.cliente.dto.ClienteCreateRequest;
import br.com.frenteloja.api.cliente.dto.ClienteResponse;
import br.com.frenteloja.api.cliente.dto.ClienteUpdateRequest;
import br.com.frenteloja.api.cliente.entity.Cliente;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Converte DTO <-> Entidade manualmente (didático e sem mágica).
 * Em projetos maiores, MapStruct gera isso automaticamente.
 *
 * Aqui também ficam os PADRÕES das colunas NOT NULL: como o Hibernate envia NULL para
 * campo nulo (não usa o DEFAULT do banco), preenchemos os valores que o banco usaria.
 */
@Component
public class ClienteMapper {

    public Cliente toEntity(ClienteCreateRequest r) {
        Cliente c = new Cliente();
        c.setCodCliente(r.codCliente().trim());
        c.setNomeCliente(r.nomeCliente());
        c.setRazSocial(r.razSocial());
        c.setCgc(r.cgc());
        c.setPesJur(r.pesJur());
        c.setRuaEnd(r.ruaEnd());
        c.setNumeroEnd(r.numeroEnd());
        c.setBairroEnd(r.bairroEnd());
        c.setCidadeEnd(r.cidadeEnd());
        c.setCodVendedor(r.codVendedor());

        // padrões equivalentes aos DEFAULTs do banco
        c.setDataCadastro(LocalDate.now());
        c.setUltAtual(LocalDate.now());
        c.setCepOk(false);
        c.setConsumidFinal(valorOu(r.consumidFinal(), "S"));
        c.setContrConsumo(valorOu(r.contrConsumo(), "S"));
        c.setCodRegTrib(valorOu(r.codRegTrib(), "3"));
        c.setValorCont(r.valorCont() != null ? r.valorCont() : BigDecimal.ZERO);
        return c;
    }

    /** Aplica os dados na entidade JÁ carregada; o JPA detecta a mudança (dirty checking) e faz o UPDATE. */
    public void atualizar(Cliente c, ClienteUpdateRequest r) {
        c.setNomeCliente(r.nomeCliente());
        c.setRazSocial(r.razSocial());
        c.setCgc(r.cgc());
        c.setPesJur(r.pesJur());
        c.setRuaEnd(r.ruaEnd());
        c.setNumeroEnd(r.numeroEnd());
        c.setBairroEnd(r.bairroEnd());
        c.setCidadeEnd(r.cidadeEnd());
        c.setCodVendedor(r.codVendedor());

        if (r.consumidFinal() != null) c.setConsumidFinal(r.consumidFinal());
        if (r.contrConsumo() != null) c.setContrConsumo(r.contrConsumo());
        if (r.codRegTrib() != null) c.setCodRegTrib(r.codRegTrib());
        if (r.valorCont() != null) c.setValorCont(r.valorCont());
        c.setUltAtual(LocalDate.now());
    }

    public ClienteResponse toResponse(Cliente c) {
        return new ClienteResponse(
                c.getCodCliente(), c.getNomeCliente(), c.getRazSocial(), c.getCgc(), c.getPesJur(),
                c.getDataCadastro(), c.getRuaEnd(), c.getNumeroEnd(), c.getBairroEnd(), c.getCidadeEnd(),
                c.getCodVendedor(), c.getConsumidFinal(), c.getContrConsumo(), c.getCodRegTrib(),
                c.getValorCont(), c.getCepOk(), c.getUltAtual());
    }

    private static String valorOu(String valor, String padrao) {
        return valor != null ? valor : padrao;
    }
}
