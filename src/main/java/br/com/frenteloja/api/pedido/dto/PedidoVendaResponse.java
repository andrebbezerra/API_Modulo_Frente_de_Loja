package br.com.frenteloja.api.pedido.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Saída da API: chave composta, cliente (só o código, para não disparar o LAZY),
 * valores comerciais e os totais que já existem na tabela.
 */
public record PedidoVendaResponse(

        Integer empresa,
        Integer filial,
        String tipo,
        Long pedido,

        String cliente,

        LocalDate data,
        Integer localSaida,
        Integer vendedor,

        BigDecimal entrada,
        BigDecimal desconto,
        BigDecimal frete,
        BigDecimal montagem,

        BigDecimal totMerc,
        BigDecimal totIpi,
        BigDecimal totIcms,
        BigDecimal totIcmsSt,
        BigDecimal vlrDiversos,

        String bloqueado,
        String fechado,

        OffsetDateTime dataAlt,
        OffsetDateTime dtInclusao
) {
}
