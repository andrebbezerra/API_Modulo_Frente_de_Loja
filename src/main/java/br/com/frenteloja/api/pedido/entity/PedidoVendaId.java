package br.com.frenteloja.api.pedido.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class PedidoVendaId implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer empresa;   // @Id empresa
    private Integer filial;    // @Id filial
    private String tipo;       // @Id tipo
    private Long pedido;       // @Id pedido
}
