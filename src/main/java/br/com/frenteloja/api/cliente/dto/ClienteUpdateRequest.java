package br.com.frenteloja.api.cliente.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO de ENTRADA para atualizar. Não tem codCliente: a chave vem na URL (PUT /clientes/{codigo})
 * e a PK nunca muda. Campos opcionais nulos = mantém o valor atual.
 */
public record ClienteUpdateRequest(
        @NotBlank @Size(max = 15) String nomeCliente,
        @NotBlank @Size(max = 40) String razSocial,
        @NotBlank @Size(max = 18) String cgc,
        @NotBlank @Pattern(regexp = "[FJ]", message = "deve ser F (física) ou J (jurídica)") String pesJur,
        @NotBlank @Size(max = 60) String ruaEnd,
        @NotBlank @Size(max = 10) String numeroEnd,
        @NotBlank @Size(max = 60) String bairroEnd,
        @NotNull @Min(0) @Max(9999) Integer cidadeEnd,
        @NotNull @Min(0) @Max(9999) Integer codVendedor,
        @Pattern(regexp = "[SN]", message = "deve ser S ou N") String consumidFinal,
        @Pattern(regexp = "[SN]", message = "deve ser S ou N") String contrConsumo,
        @Pattern(regexp = "[123]", message = "deve ser 1, 2 ou 3") String codRegTrib,
        @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal valorCont
) {
}
