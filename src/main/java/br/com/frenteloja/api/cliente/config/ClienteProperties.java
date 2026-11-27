package br.com.frenteloja.api.cliente.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Lê as propriedades "app.clientes.*" do application.yml (tipado e validado na subida).
 * permitirExclusaoFisica = false por padrão: protege os dados reais da base.
 */
@ConfigurationProperties(prefix = "app.clientes")
public record ClienteProperties(boolean permitirExclusaoFisica) {
}
