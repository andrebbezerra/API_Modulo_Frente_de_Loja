package br.com.frenteloja.api.pedido.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Alteração do pedido. A chave (empresa, filial, tipo, pedido) não muda, então não vem aqui.
 * Campo nulo = "não mexe" (mesma semântica do ClienteUpdateRequest).
 */
public record PedidoVendaUpdateRequest(

        LocalDate data,

        @PositiveOrZero
        Integer localSaida,

        @PositiveOrZero
        Integer vendedor,

        @DecimalMin("0.00")
        BigDecimal entrada,

        @DecimalMin("0.00")
        BigDecimal desconto,

        @DecimalMin("0.00")
        BigDecimal frete,

        @DecimalMin("0.00")
        BigDecimal montagem
) {
}
