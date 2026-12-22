package com.gabriel.meets.messaging;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Escuta a fila dos Encontros. A mensagem só é confirmada depois que a transação terminou.
 */
@Component
@ConditionalOnProperty(name = "garage.messaging.enabled", havingValue = "true",
    matchIfMissing = true)
public class InboxListener {

  private static final Logger LOG = LoggerFactory.getLogger(InboxListener.class);

  private final Inbox inbox;
  private final RabbitTemplate rabbit;

  /**
   * Monta o ouvinte.
   *
   * @param inbox  caixa de entrada
   * @param rabbit conexão com o RabbitMQ
   */
  public InboxListener(Inbox inbox, RabbitTemplate rabbit) {
    this.inbox = inbox;
    this.rabbit = rabbit;
  }

  /**
   * Trata uma mensagem. Nas primeiras falhas ela é recusada e volta depois de uma espera. Na
   * última, vai para a fila de erros com o motivo.
   *
   * @param message mensagem recebida
   */
  @RabbitListener(queues = GarageTopology.INBOX_QUEUE)
  public void onMessage(Message message) {
    try {
      inbox.receive(message.getBody());
    } catch (RuntimeException error) {
      int attempt = failuresOf(message) + 1;
      LOG.warn("Mensagem {}, tentativa {}: {}", message.getMessageProperties().getType(),
          attempt, error.getMessage());
      if (attempt < GarageTopology.MAX_ATTEMPTS) {
        throw new AmqpRejectAndDontRequeueException("Volta para a fila de espera", error);
      }
      message.getMessageProperties().setHeader("x-error", error.getMessage());
      rabbit.send(GarageTopology.DEAD_EXCHANGE, GarageTopology.SERVICE, message);
    }
  }

  /** Quantas vezes a mensagem já foi recusada. O próprio RabbitMQ conta, no cabeçalho x-death. */
  private static int failuresOf(Message message) {
    if (message.getMessageProperties().getHeaders().get("x-death") instanceof List<?> deaths) {
      for (Object item : deaths) {
        if (item instanceof Map<?, ?> death
            && GarageTopology.INBOX_QUEUE.equals(String.valueOf(death.get("queue")))
            && death.get("count") instanceof Number count) {
          return count.intValue();
        }
      }
    }
    return 0;
  }
}
