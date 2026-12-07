package br.com.frenteloja.api.pedido.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Dados para incluir um item em um pedido de venda.
 *
 * Obrigatórios: a chave composta do item e o produto, a quantidade e o valor unitário.
 * Os demais valores são opcionais e podem receber os padrões definidos pela entidade.
 * Totais calculados não entram aqui.
 */
public record ItemPedidoVendaCreateRequest(
        @NotNull @Positive @Max(9999)
        Integer empresa,

        @NotNull @Positive @Max(9999)
        Integer filial,

        @NotBlank @Size(max = 3)
        String tipo,

        @NotNull @Positive @Max(9999999999L)
        Long pedido,

        @NotNull @Positive @Max(9999)
        Integer item,

        @NotNull @Positive @Max(999999)
        Integer produto,

        @NotNull @Positive @Digits(integer = 8, fraction = 4)
        BigDecimal qtd,

        @PositiveOrZero @Digits(integer = 10, fraction = 4)
        BigDecimal desct,

        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 4)
        BigDecimal vlrunit,

        @PositiveOrZero @Digits(integer = 4, fraction = 2)
        BigDecimal aliqIpi,

        @PositiveOrZero @Max(9999)
        Integer vendedor,

        @PositiveOrZero @Digits(integer = 10, fraction = 2)
        BigDecimal valorMont,

        @PositiveOrZero @Max(999999)
        Integer cfop,

        @PositiveOrZero @Digits(integer = 10, fraction = 2)
        BigDecimal qtdeRef,

        @PositiveOrZero @Max(99)
        Integer planoRef,

        @PositiveOrZero @Max(99)
        Integer tipoRef,

        @PositiveOrZero @Digits(integer = 12, fraction = 2)
        BigDecimal vlrRef,

        @PositiveOrZero @Digits(integer = 8, fraction = 4)
        BigDecimal qtdeGarantia,

        @PositiveOrZero @Max(99)
        Integer planoGar,

        @PositiveOrZero @Digits(integer = 12, fraction = 2)
        BigDecimal vlrGarantia,

        @Size(max = 1)
        String tipoEntrega,

        @PositiveOrZero @Max(999999)
        Integer skuKit
) {
}
