package br.com.frenteloja.api.pedido.entity;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ItemPedidoVendaId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer empresa;
    private Integer filial;
    private String tipo;
    private Long pedido;
    private Integer item;
}
