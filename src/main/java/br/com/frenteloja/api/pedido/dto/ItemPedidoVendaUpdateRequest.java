package br.com.frenteloja.api.pedido.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Campos alteráveis do item; nulo significa manter o valor atual. */
public record ItemPedidoVendaUpdateRequest(
        @Positive @Max(999999) Integer produto,
        @Positive @Digits(integer = 8, fraction = 4) BigDecimal qtd,
        @PositiveOrZero @Digits(integer = 10, fraction = 4) BigDecimal desct,
        @DecimalMin("0.00") @Digits(integer = 10, fraction = 4) BigDecimal vlrunit,
        @PositiveOrZero @Digits(integer = 4, fraction = 2) BigDecimal aliqIpi,
        @PositiveOrZero @Max(9999) Integer vendedor,
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal valorMont,
        @PositiveOrZero @Max(999999) Integer cfop,
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal qtdeRef,
        @PositiveOrZero @Max(99) Integer planoRef,
        @PositiveOrZero @Max(99) Integer tipoRef,
        @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal vlrRef,
        @PositiveOrZero @Digits(integer = 8, fraction = 4) BigDecimal qtdeGarantia,
        @PositiveOrZero @Max(99) Integer planoGar,
        @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal vlrGarantia,
        @Size(max = 1) String tipoEntrega,
        @PositiveOrZero @Max(999999) Integer skuKit
) {
}