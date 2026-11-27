package br.com.frenteloja.api.cliente.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** DTO de SAÍDA: o que a API devolve ao front-end. */
public record ClienteResponse(
        String codCliente,
        String nomeCliente,
        String razSocial,
        String cgc,
        String pesJur,
        LocalDate dataCadastro,
        String ruaEnd,
        String numeroEnd,
        String bairroEnd,
        Integer cidadeEnd,
        Integer codVendedor,
        String consumidFinal,
        String contrConsumo,
        String codRegTrib,
        BigDecimal valorCont,
        Boolean cepOk,
        LocalDate ultAtual
) {
}
