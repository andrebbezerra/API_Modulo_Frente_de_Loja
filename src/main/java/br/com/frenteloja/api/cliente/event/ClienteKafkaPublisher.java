package br.com.frenteloja.api.cliente.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Envia o evento ao Kafka SOMENTE depois do COMMIT do banco (AFTER_COMMIT).
 * Assim nunca publicamos "cliente criado" para uma transação que acabou sofrendo rollback.
 * Só existe quando app.kafka.enabled=true.
 * A chave da mensagem é o código do cliente: eventos do mesmo cliente caem na mesma partição (ordem preservada).
 */
@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@Slf4j
public class ClienteKafkaPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topico;

    public ClienteKafkaPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                 ObjectMapper objectMapper,
                                 @Value("${app.kafka.topico-clientes}") String topico) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topico = topico;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoOcorrerEvento(ClienteEvent evento) {
        try {
            String json = objectMapper.writeValueAsString(evento);
            kafkaTemplate.send(topico, evento.codCliente(), json).whenComplete((resultado, erro) -> {
                if (erro != null) {
                    log.error("Falha ao publicar evento {} do cliente {}", evento.tipo(), evento.codCliente(), erro);
                } else {
                    log.debug("Evento {} do cliente {} publicado em {}", evento.tipo(), evento.codCliente(), topico);
                }
            });
        } catch (JsonProcessingException e) {
            log.error("Falha ao serializar evento do cliente {}", evento.codCliente(), e);
        }
    }
}
