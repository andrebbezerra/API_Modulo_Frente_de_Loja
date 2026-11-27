package br.com.frenteloja.api.cliente.event;

import java.time.Instant;

/**
 * Evento de domínio publicado a cada mudança de cliente.
 * Se app.kafka.enabled=true, vai para o tópico Kafka; senão é ignorado.
 */
public record ClienteEvent(Tipo tipo, String codCliente, String nomeCliente, Instant ocorridoEm) {

    public enum Tipo { CRIADO, ATUALIZADO, EXCLUIDO }

    public static ClienteEvent de(Tipo tipo, String codCliente, String nomeCliente) {
        return new ClienteEvent(tipo, codCliente, nomeCliente, Instant.now());
    }
}
