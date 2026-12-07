package br.com.frenteloja.api.pedido.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "esiteven", schema = "public")
@IdClass(ItemPedidoVendaId.class)
@Getter
@Setter
@NoArgsConstructor
public class ItemPedidoVenda {

    // ========================= CHAVE PRIMARIA COMPOSTA REFERENCIADA NA CLASSE ITEMPEDIDOVENDA ================

    @Id
    @Column(name = "empresa", columnDefinition = "numeric(4,0)", nullable = false)
    private Integer empresa = 0;

    @Id
    @Column(name = "filial", columnDefinition = "numeric(4,0)", nullable = false)
    private Integer filial = 0;

    @Id
    @Column(name = "tipo", length = 3, nullable = false)
    private String tipo = " ";

    @Id
    @Column(name = "pedido", columnDefinition = "numeric(10,0)", nullable = false)
    private Long pedido = 0L;

    @Id
    @Column(name = "item", columnDefinition = "numeric(4,0)", nullable = false)
    private Integer item = 0;

    // ========================= RELACIONAMENTOS ===============================================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
            @JoinColumn(name = "empresa", referencedColumnName = "empresa", insertable = false, updatable = false),
            @JoinColumn(name = "filial", referencedColumnName = "filial", insertable = false, updatable = false),
            @JoinColumn(name = "tipo", referencedColumnName = "tipo", insertable = false, updatable = false),
            @JoinColumn(name = "pedido", referencedColumnName = "pedido", insertable = false, updatable = false)
    })
    private PedidoVenda pedidoVenda;

    // ========================= COLUNAS OBRIGATORIAS ===========================================================

    @Column(name = "produto", columnDefinition = "numeric(6,0)", nullable = false)
    private Integer produto = 0;
    @Column(name = "qtd", precision = 12, scale = 4, nullable = false)
    private BigDecimal qtd = BigDecimal.ZERO;
    @Column(name = "desct", precision = 14, scale = 4, nullable = false)
    private BigDecimal desct = BigDecimal.ZERO;
    @Column(name = "vlrunit", precision = 14, scale = 4, nullable = false)
    private BigDecimal vlrunit = BigDecimal.ZERO;
    @Column(name = "totven", precision = 14, scale = 4, nullable = false)
    private BigDecimal totven = BigDecimal.ZERO;
    @Column(name = "aliq_ipi", precision = 6, scale = 2, nullable = false)
    private BigDecimal aliqIpi = BigDecimal.ZERO;
    @Column(name = "valor_ipi", precision = 14, scale = 4, nullable = false)
    private BigDecimal valorIpi = BigDecimal.ZERO;
    @Column(name = "vendedor", columnDefinition = "numeric(4,0)", nullable = false)
    private Integer vendedor = 0;
    @Column(name = "valor_mont", precision = 12, scale = 2, nullable = false)
    private BigDecimal valorMont = BigDecimal.ZERO;
    @Column(name = "cfop", columnDefinition = "numeric(6,0)", nullable = false)
    private Integer cfop = 0;
    @Column(name = "qtde_ref", precision = 12, scale = 2, nullable = false)
    private BigDecimal qtdeRef = BigDecimal.ZERO;
    @Column(name = "plano_ref", columnDefinition = "numeric(2,0)", nullable = false)
    private Integer planoRef = 0;
    @Column(name = "tipo_ref", columnDefinition = "numeric(2,0)", nullable = false)
    private Integer tipoRef = 0;
    @Column(name = "vlr_ref", precision = 14, scale = 2, nullable = false)
    private BigDecimal vlrRef = BigDecimal.ZERO;
    @Column(name = "qtde_garantia", precision = 12, scale = 4, nullable = false)
    private BigDecimal qtdeGarantia = BigDecimal.ZERO;
    @Column(name = "plano_gar", columnDefinition = "numeric(2,0)", nullable = false)
    private Integer planoGar = 0;
    @Column(name = "vlr_garantia", precision = 14, scale = 2, nullable = false)
    private BigDecimal vlrGarantia = BigDecimal.ZERO;
    @Column(name = "tipo_entrega", length = 1, nullable = false)
    private String tipoEntrega = " ";
    @Column(name = "sku_kit", columnDefinition = "numeric(6,0)", nullable = false)
    private Integer skuKit = 0;

    // Igualdade baseada na PK composta (mesmo critério da entidade Cliente).
    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof ItemPedidoVenda outro
                && empresa != null && empresa.equals(outro.empresa)
                && filial != null && filial.equals(outro.filial)
                && tipo != null && tipo.equals(outro.tipo)
                && pedido != null && pedido.equals(outro.pedido)
                && item != null && item.equals(outro.item));
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
