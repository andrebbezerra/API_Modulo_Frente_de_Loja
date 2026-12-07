package br.com.frenteloja.api.pedido.dto;

import java.math.BigDecimal;

/** Saída da API para um item do pedido de venda. */
public record ItemPedidoVendaResponse(
        Integer empresa,
        Integer filial,
        String tipo,
        Long pedido,
        Integer item,
        Integer produto,
        BigDecimal qtd,
        BigDecimal desct,
        BigDecimal vlrunit,
        BigDecimal totven,
        BigDecimal aliqIpi,
        BigDecimal valorIpi,
        Integer vendedor,
        BigDecimal valorMont,
        Integer cfop,
        BigDecimal qtdeRef,
        Integer planoRef,
        Integer tipoRef,
        BigDecimal vlrRef,
        BigDecimal qtdeGarantia,
        Integer planoGar,
        BigDecimal vlrGarantia,
        String tipoEntrega,
        Integer skuKit
) {
}