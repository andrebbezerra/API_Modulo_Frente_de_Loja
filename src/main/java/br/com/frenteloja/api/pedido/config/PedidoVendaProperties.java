package br.com.frenteloja.api.pedido.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Lê as propriedades "app.pedidos.*" do application.yml (tipado e validado na subida).
 * permitirExclusaoFisica = false por padrão: protege os dados reais da base.
 */
@ConfigurationProperties(prefix = "app.pedidos")
public record PedidoVendaProperties(boolean permitirExclusaoFisica) {
}
