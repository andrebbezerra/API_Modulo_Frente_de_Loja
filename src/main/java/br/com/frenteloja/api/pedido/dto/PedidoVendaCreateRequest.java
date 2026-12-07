package br.com.frenteloja.api.pedido.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Dados para abrir um pedido de venda.
 *
 * Obrigatórios: a chave composta (empresa, filial, tipo, pedido) e o cliente.
 * O resto é opcional e o mapper aplica o DEFAULT do banco quando vier nulo.
 * Totais (tot_merc, tot_ipi, tot_icms...) não entram aqui: são calculados a partir dos itens.
 */
public record PedidoVendaCreateRequest(

        @NotNull @Positive
        Integer empresa,

        @NotNull @Positive
        Integer filial,

        /** 'PED', 'ORC'... (varchar(3)). */
        @NotBlank @Size(max = 3)
        String tipo,

        @NotNull @Positive
        Long pedido,

        /** crcli.cod_cliente (varchar(6)). */
        @NotBlank @Size(max = 6)
        String cliente,

        /** Sem valor = hoje (DEFAULT now() do banco). */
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
        BigDecimal frete
) {
}
