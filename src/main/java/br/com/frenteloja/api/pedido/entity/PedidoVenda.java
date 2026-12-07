package br.com.frenteloja.api.pedido.entity;

import br.com.frenteloja.api.cliente.entity.Cliente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Mapeamento parcial da tabela legada public.espedven (cabeçalho de pedido de venda).
 *
 * A tabela tem ~240 colunas, mas aqui mapeamos SÓ a chave primária composta
 * (empresa, filial, tipo, pedido), as colunas NOT NULL e o relacionamento com Cliente.
 * Pelo mesmo critério do mapeamento de Cliente/crcli:
 *  - recnum numeric(18,0) DEFAULT nextval('espedven_dfseq') NÃO é mapeado: o banco gera.
 *  - INSERT/UPDATE do Hibernate tocam apenas as colunas mapeadas; as demais ficam
 *    com o DEFAULT do banco e as já existentes não são sobrescritas.
 *  - As regras (CHECK, FK, tamanhos) continuam valendo no banco; repita as principais
 *    nos DTOs com Bean Validation para devolver 400 antes de chegar ao Postgres.
 *
 * Por que columnDefinition = "numeric(4,0)" nos campos Integer?
 *  - No banco essas colunas são numeric(4,0), não integer. O Hibernate aceita a diferença em
 *    runtime (o Postgres converte int -> numeric), mas com spring.jpa.hibernate.ddl-auto=validate
 *    ele aborta a subida com "wrong column type ... found [numeric], but expecting [integer]".
 *    Informar o tipo real deixa o validate passar. É o mesmo ajuste que o mapeamento de Cliente
 *    (crcli.cidade_end / cod_vendedor) vai precisar se você usar validate.
 *
 * Chave primária composta:
 *   CONSTRAINT espedven_pkey PRIMARY KEY (empresa, filial, tipo, pedido)
 *
 * Relacionamentos da tabela (FOREIGN KEY no banco):
 *  1) cliente -> public.crcli(cod_cliente)            MATCH FULL, ON UPDATE CASCADE, ON DELETE RESTRICT  [OBRIGATÓRIO]
 *     => mapeado abaixo como @ManyToOne Cliente.
 *  2) (empresa, filial) -> public.esparam(empresa, filial)  [OBRIGATÓRIO]
 *     => as colunas já são parte da PK; ficam como Integer simples. Para virar relacionamento,
 *        a entidade Esparam precisa existir e o mapeamento deve usar @MapsId (o id passa a vir
 *        do relacionamento), por isso não é feito aqui.
 *  3) (filial, condicao, empresa) -> public.escondic(filial, codigo, empresa)
 *     => condicao é NULLABLE, então a FK não é obrigatória e não entra neste mapeamento mínimo.
 *  4) tipo -> public.estipped(tipo)  [OBRIGATÓRIO]
 *     => coluna é parte da PK; fica como String simples (mesmo motivo do item 2).
 *  5) id_tbl_nfe -> nf.tbl_nfe(id_nfe) ON DELETE SET NULL
 *     => id_tbl_nfe é NULLABLE; não entra no mapeamento mínimo.
 *
 * Quando as entidades Escondic, Esparam, Estipped e TblNfe existirem, os trechos comentados
 * em RELACIONAMENTOS OPCIONAIS (no fim da classe) mostram como trocar a coluna pela associação.
 */
@Entity
@Table(name = "espedven", schema = "public")
@IdClass(PedidoVendaId.class)
@Getter
@Setter
@NoArgsConstructor
public class PedidoVenda {

    // ======================= CHAVE PRIMÁRIA COMPOSTA =======================

    /** PK 1/4. numeric(4,0) NOT NULL DEFAULT 0. */
    @Id
    @Column(name = "empresa", columnDefinition = "numeric(4,0)", nullable = false)
    private Integer empresa = 0;

    /** PK 2/4. numeric(4,0) NOT NULL DEFAULT 0. */
    @Id
    @Column(name = "filial", columnDefinition = "numeric(4,0)", nullable = false)
    private Integer filial = 0;

    /** PK 3/4. varchar(3) NOT NULL DEFAULT ' '. FK para estipped(tipo) — ver item 4 do javadoc. */
    @Id
    @Column(name = "tipo", length = 3, nullable = false)
    private String tipo = " ";

    /** PK 4/4. numeric(10,0) NOT NULL DEFAULT 0. Long porque 10 dígitos estouram Integer. */
    @Id
    @Column(name = "pedido", columnDefinition = "numeric(10,0)", nullable = false)
    private Long pedido = 0L;

    // ========================== RELACIONAMENTOS ===========================

    /**
     * FK obrigatória: espedven.cliente -> crcli.cod_cliente (varchar(6), MATCH FULL).
     * A coluna do banco continua sendo "cliente"; o Hibernate usa o @Id de Cliente.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente", nullable = false)
    private Cliente cliente;

    // ======================== COLUNAS OBRIGATÓRIAS ========================

    /** date NOT NULL DEFAULT now(). */
    @Column(name = "data", nullable = false)
    private LocalDate data;

    /** numeric(4,0) NOT NULL DEFAULT 0. FK para local de saída/estoque. */
    @Column(name = "local_saida", columnDefinition = "numeric(4,0)", nullable = false)
    private Integer localSaida = 0;

    /** numeric(4,0) NOT NULL DEFAULT 0. */
    @Column(name = "vendedor", columnDefinition = "numeric(4,0)", nullable = false)
    private Integer vendedor = 0;

    /** numeric(14,4) NOT NULL DEFAULT 0. */
    @Column(name = "entrada", precision = 14, scale = 4, nullable = false)
    private BigDecimal entrada = BigDecimal.ZERO;

    /** numeric(6,0) NOT NULL DEFAULT 0. */
    @Column(name = "cfo", columnDefinition = "numeric(6,0)", nullable = false)
    private Integer cfo = 0;

    /** numeric(4,0) NOT NULL DEFAULT 0. */
    @Column(name = "qtdit", columnDefinition = "numeric(4,0)", nullable = false)
    private Integer qtdit = 0;

    /** numeric(2,0) NOT NULL DEFAULT 0. */
    @Column(name = "flag", columnDefinition = "numeric(2,0)", nullable = false)
    private Integer flag = 0;

    /** numeric(14,4) NOT NULL DEFAULT 0. */
    @Column(name = "desct_ntf", precision = 14, scale = 4, nullable = false)
    private BigDecimal desctNtf = BigDecimal.ZERO;

    /** numeric(12,4) NOT NULL DEFAULT 0. */
    @Column(name = "qtde_pend", precision = 12, scale = 4, nullable = false)
    private BigDecimal qtdePend = BigDecimal.ZERO;

    /** numeric(14,4) NOT NULL DEFAULT 0. */
    @Column(name = "acess", precision = 14, scale = 4, nullable = false)
    private BigDecimal acess = BigDecimal.ZERO;

    /** numeric(14,4) NOT NULL DEFAULT 0. */
    @Column(name = "financ", precision = 14, scale = 4, nullable = false)
    private BigDecimal financ = BigDecimal.ZERO;

    /** numeric(14,4) NOT NULL DEFAULT 0. */
    @Column(name = "tot_merc", precision = 14, scale = 4, nullable = false)
    private BigDecimal totMerc = BigDecimal.ZERO;

    /** numeric(14,4) NOT NULL DEFAULT 0. */
    @Column(name = "tot_ipi", precision = 14, scale = 4, nullable = false)
    private BigDecimal totIpi = BigDecimal.ZERO;

    /** numeric(14,4) NOT NULL DEFAULT 0. */
    @Column(name = "desconto", precision = 14, scale = 4, nullable = false)
    private BigDecimal desconto = BigDecimal.ZERO;

    /** timestamptz NOT NULL DEFAULT now(). */
    @Column(name = "data_alt", nullable = false)
    private OffsetDateTime dataAlt;

    /** numeric(14,4) NOT NULL DEFAULT 0. */
    @Column(name = "frete", precision = 14, scale = 4, nullable = false)
    private BigDecimal frete = BigDecimal.ZERO;

    /** numeric(14,4) NOT NULL DEFAULT 0. */
    @Column(name = "montagem", precision = 14, scale = 4, nullable = false)
    private BigDecimal montagem = BigDecimal.ZERO;

    /** varchar(1) NOT NULL DEFAULT 'S'. */
    @Column(name = "bloqueado", length = 1, nullable = false)
    private String bloqueado = "S";

    /** numeric(14,4) NOT NULL DEFAULT 0. */
    @Column(name = "valor_garantia", precision = 14, scale = 4, nullable = false)
    private BigDecimal valorGarantia = BigDecimal.ZERO;

    /** numeric(12,2) NOT NULL DEFAULT 0. */
    @Column(name = "frete_web", precision = 12, scale = 2, nullable = false)
    private BigDecimal freteWeb = BigDecimal.ZERO;

    /** varchar(1) NOT NULL DEFAULT 'N'. */
    @Column(name = "fechado", length = 1, nullable = false)
    private String fechado = "N";

    /** varchar(1) NOT NULL DEFAULT 'N'. */
    @Column(name = "reposicao", length = 1, nullable = false)
    private String reposicao = "N";

    /** numeric(12,2) NOT NULL DEFAULT 0. */
    @Column(name = "valor_ref", precision = 12, scale = 2, nullable = false)
    private BigDecimal valorRef = BigDecimal.ZERO;

    /** varchar(1) NOT NULL DEFAULT '1'. Indicador de destino da operação (indIEDest da NF-e). */
    @Column(name = "indiedest", length = 1, nullable = false)
    private String indiedest = "1";

    /** varchar(1) NOT NULL DEFAULT '0'. */
    @Column(name = "ind_final", length = 1, nullable = false)
    private String indFinal = "0";

    /** timestamptz NOT NULL DEFAULT now(). */
    @Column(name = "dt_inclusao", nullable = false)
    private OffsetDateTime dtInclusao;

    /** numeric(6,0) NOT NULL DEFAULT 0. */
    @Column(name = "ordem_servico", columnDefinition = "numeric(6,0)", nullable = false)
    private Integer ordemServico = 0;

    /** numeric(4,0) NOT NULL DEFAULT 0. */
    @Column(name = "emp_trf", columnDefinition = "numeric(4,0)", nullable = false)
    private Integer empTrf = 0;

    /** numeric(16,2) NOT NULL DEFAULT 0. */
    @Column(name = "tot_icms", precision = 16, scale = 2, nullable = false)
    private BigDecimal totIcms = BigDecimal.ZERO;

    /** numeric(15,2) NOT NULL DEFAULT 0. */
    @Column(name = "tot_icms_st", precision = 15, scale = 2, nullable = false)
    private BigDecimal totIcmsSt = BigDecimal.ZERO;

    /** numeric(14,4) NOT NULL DEFAULT 0. */
    @Column(name = "vlr_diversos", precision = 14, scale = 4, nullable = false)
    private BigDecimal vlrDiversos = BigDecimal.ZERO;

    /** boolean NOT NULL DEFAULT false. */
    @Column(name = "frete_nfe", nullable = false)
    private Boolean freteNfe = Boolean.FALSE;

    /** varchar(1) NOT NULL DEFAULT 'N'. */
    @Column(name = "gera_boleto", length = 1, nullable = false)
    private String geraBoleto = "N";

    /** varchar(1) NOT NULL DEFAULT 'N'. */
    @Column(name = "gera_bordero", length = 1, nullable = false)
    private String geraBordero = "N";

    // ============================ CALLBACKS ===============================

    /**
     * O Hibernate envia no INSERT todas as colunas mapeadas (inclusive NULL), e NULL
     * violaria o NOT NULL — o DEFAULT now() do banco só vale para colunas omitidas.
     * Por isso preenchemos as datas quando o objeto chega nulas.
     * Ajuste aqui se a regra de data_alt for "data da última alteração" (aí use @PreUpdate também).
     */
    @PrePersist
    void preencherDatasPadrao() {
        if (data == null) {
            data = LocalDate.now();
        }
        if (dataAlt == null) {
            dataAlt = OffsetDateTime.now();
        }
        if (dtInclusao == null) {
            dtInclusao = OffsetDateTime.now();
        }
    }

    // Igualdade baseada na PK composta (mesmo critério da entidade Cliente).
    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof PedidoVenda outro
                && empresa != null && empresa.equals(outro.empresa)
                && filial != null && filial.equals(outro.filial)
                && tipo != null && tipo.equals(outro.tipo)
                && pedido != null && pedido.equals(outro.pedido));
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    /*
     * ===================== RELACIONAMENTOS OPCIONAIS =====================
     * Descomente cada bloco quando a entidade correspondente existir no projeto.
     * Todos usam insertable/updatable = false onde a coluna já é escrita pela PK ou
     * onde a FK é opcional e deve continuar vindo de outro ponto do sistema.
     *
     * // item 2: (empresa, filial) -> esparam  [com @MapsId, ver javadoc da classe]
     * @ManyToOne(fetch = FetchType.LAZY)
     * @JoinColumns({
     *     @JoinColumn(name = "empresa", referencedColumnName = "empresa", insertable = false, updatable = false),
     *     @JoinColumn(name = "filial",  referencedColumnName = "filial",  insertable = false, updatable = false)
     * })
     * private Esparam parametros;
     *
     * // item 3: (filial, condicao, empresa) -> escondic  [condicao é nullable]
     * @Column(name = "condicao")
     * private Integer condicao;
     *
     * @ManyToOne(fetch = FetchType.LAZY)
     * @JoinColumns({
     *     @JoinColumn(name = "filial",   referencedColumnName = "filial", insertable = false, updatable = false),
     *     @JoinColumn(name = "condicao", referencedColumnName = "codigo", insertable = false, updatable = false),
     *     @JoinColumn(name = "empresa",  referencedColumnName = "empresa", insertable = false, updatable = false)
     * })
     * private Escondic condicaoPagamento;
     *
     * // item 4: tipo -> estipped  [tipo é parte da PK]
     * @ManyToOne(fetch = FetchType.LAZY)
     * @JoinColumn(name = "tipo", referencedColumnName = "tipo", insertable = false, updatable = false)
     * private Estipped tipoPedido;
     *
     * // item 5: id_tbl_nfe -> nf.tbl_nfe(id_nfe)  [nullable]
     * @Column(name = "id_tbl_nfe")
     * private Integer idTblNfe;
     *
     * @ManyToOne(fetch = FetchType.LAZY)
     * @JoinColumn(name = "id_tbl_nfe", referencedColumnName = "id_nfe", insertable = false, updatable = false)
     * private TblNfe nfe;
     */
}

