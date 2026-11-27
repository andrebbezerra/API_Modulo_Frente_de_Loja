package br.com.frenteloja.api.cliente.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO de ENTRADA para incluir cliente. É um "record" (Java 16+): imutável, sem getters/setters.
 * Por que DTO e não a entidade? Para não expor o banco legado (170 colunas) na API
 * e poder evoluir um sem quebrar o outro. As anotações abaixo são Bean Validation:
 * o @Valid no controller as executa e devolve 400 se algo estiver errado.
 *
 * Campos opcionais (consumidFinal, contrConsumo, codRegTrib, valorCont) recebem padrão no mapper.
 */
public record ClienteCreateRequest(
        @NotBlank @Size(max = 6) @Schema(example = "900001") String codCliente,
        @NotBlank @Size(max = 15) @Schema(example = "JOAO SILVA") String nomeCliente,
        @NotBlank @Size(max = 40) @Schema(example = "JOAO DA SILVA LTDA") String razSocial,
        @NotBlank @Size(max = 18) @Schema(example = "123.456.789-09") String cgc,
        @NotBlank @Pattern(regexp = "[FJ]", message = "deve ser F (física) ou J (jurídica)") String pesJur,
        @NotBlank @Size(max = 60) String ruaEnd,
        @NotBlank @Size(max = 10) String numeroEnd,
        @NotBlank @Size(max = 60) String bairroEnd,
        @NotNull @Min(0) @Max(9999) @Schema(description = "Código em public.gecidade", example = "1") Integer cidadeEnd,
        @NotNull @Min(0) @Max(9999) Integer codVendedor,
        @Pattern(regexp = "[SN]", message = "deve ser S ou N") String consumidFinal,
        @Pattern(regexp = "[SN]", message = "deve ser S ou N") String contrConsumo,
        @Pattern(regexp = "[123]", message = "deve ser 1, 2 ou 3") String codRegTrib,
        @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal valorCont
) {
}
