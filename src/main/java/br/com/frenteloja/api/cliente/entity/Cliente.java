package br.com.frenteloja.api.cliente.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Mapeamento parcial da tabela legada public.crcli.
 *
 * A tabela tem ~170 colunas, mas aqui mapeamos SÓ a chave primária e as colunas NOT NULL.
 * Por que isso é seguro?
 *  - INSERT: o Hibernate só inclui as colunas mapeadas; as demais ficam NULL ou com o DEFAULT do banco
 *            (ex.: recnum vem da sequence crcli_dfseq, sem precisarmos mapear).
 *  - UPDATE: o Hibernate gera "UPDATE ... SET" apenas com colunas mapeadas, então as outras
 *            colunas existentes NÃO são tocadas.
 *
 * Como a tabela é legada, as regras (CHECK, FK, tamanhos) estão no banco; repetimos as
 * principais nos DTOs (Bean Validation) para devolver erro 400 claro antes de chegar ao banco.
 */
@Entity
@Table(name = "crcli", schema = "public")
@Getter
@Setter
@NoArgsConstructor
public class Cliente {

    /** PK natural (varchar(6)) informada pelo cliente da API, não gerada. */
    @Id
    @Column(name = "cod_cliente", length = 6, nullable = false)
    private String codCliente;

    @Column(name = "nome_cliente", length = 15, nullable = false)
    private String nomeCliente;

    @Column(name = "raz_social", length = 40, nullable = false)
    private String razSocial;

    @Column(name = "cgc", length = 18, nullable = false)
    private String cgc;

    @Column(name = "data_cadastro", nullable = false)
    private LocalDate dataCadastro;

    @Column(name = "rua_end", length = 60, nullable = false)
    private String ruaEnd;

    @Column(name = "bairro_end", length = 60, nullable = false)
    private String bairroEnd;

    /** FK para public.gecidade(codigo): o banco recusa códigos inexistentes. */
    @Column(name = "cidade_end", nullable = false)
    private Integer cidadeEnd;

    @Column(name = "cod_vendedor", nullable = false)
    private Integer codVendedor;

    @Column(name = "valor_cont", precision = 12, scale = 2, nullable = false)
    private BigDecimal valorCont;

    @Column(name = "ult_atual", nullable = false)
    private LocalDate ultAtual;

    /** 'S' ou 'N' (CHECK chk_crcli_cons_final). */
    @Column(name = "consumid_final", length = 1, nullable = false)
    private String consumidFinal;

    /** 'F' (física) ou 'J' (jurídica) (CHECK chk_crcli_pes_jur). Sem DEFAULT no banco: obrigatório. */
    @Column(name = "pes_jur", length = 1, nullable = false)
    private String pesJur;

    @Column(name = "numero_end", length = 10, nullable = false)
    private String numeroEnd;

    /** 'S' ou 'N' (CHECK chk_crcli_tipo_contrib). */
    @Column(name = "contr_consumo", length = 1, nullable = false)
    private String contrConsumo;

    /** Regime tributário: '1', '2' ou '3' (CHECK chk_crcli_crt). */
    @Column(name = "cod_reg_trib", length = 1, nullable = false)
    private String codRegTrib;

    @Column(name = "cep_ok", nullable = false)
    private Boolean cepOk;

    // Igualdade baseada na PK (boa prática em entidades JPA).
    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Cliente outro && codCliente != null && codCliente.equals(outro.codCliente));
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
