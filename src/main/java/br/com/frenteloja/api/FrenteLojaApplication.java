package br.com.frenteloja.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Ponto de entrada da aplicação.
 *
 * @SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan.
 * O Spring varre este pacote (e os filhos) procurando @Component, @Service, @RestController etc.
 *
 * @ConfigurationPropertiesScan registra classes @ConfigurationProperties (ex.: ClienteProperties).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class FrenteLojaApplication {

    public static void main(String[] args) {
        SpringApplication.run(FrenteLojaApplication.class, args);
    }
}
