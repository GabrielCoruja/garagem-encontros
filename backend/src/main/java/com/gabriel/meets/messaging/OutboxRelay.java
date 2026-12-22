package com.gabriel.meets.messaging;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Leva as mensagens da caixa de saída para o RabbitMQ. Se ele estiver fora do ar, elas esperam
 * no banco. Uma mensagem pode sair repetida depois de uma queda, e quem recebe ignora a segunda.
 */
@Component
@ConditionalOnProperty(name = "garage.messaging.enabled", havingValue = "true",
    matchIfMissing = true)
public class OutboxRelay {

  private static final Logger LOG = LoggerFactory.getLogger(OutboxRelay.class);
  private static final long CONFIRM_TIMEOUT_MS = 5_000;
  private static final Duration PAUSE_AFTER_FAILURE = Duration.ofSeconds(5);

  private final OutboxRepository repository;
  private final RabbitTemplate rabbit;
  private Instant pausedUntil = Instant.MIN;

  /**
   * Monta o entregador.
   *
   * @param repository caixa de saída
   * @param rabbit     conexão com o RabbitMQ
   */
  public OutboxRelay(OutboxRepository repository, RabbitTemplate rabbit) {
    this.repository = repository;
    this.rabbit = rabbit;
  }

  /**
   * Envia o que está esperando, em ordem.
   */
  @Scheduled(fixedDelayString = "${garage.messaging.relay-delay-ms:400}")
  public void sendWaiting() {
    if (Instant.now().isBefore(pausedUntil)) {
      return;
    }
    List<OutboxMessage> waiting = repository.findTop50BySentAtIsNullOrderBySeqAsc();
    try {
      for (OutboxMessage message : waiting) {
        send(message);
        message.markSent();
        repository.save(message);
      }
    } catch (AmqpException error) {
      pausedUntil = Instant.now().plus(PAUSE_AFTER_FAILURE);
      LOG.warn("RabbitMQ fora do ar, {} mensagens esperam: {}", waiting.size(),
          error.getMessage());
    }
  }

  private void send(OutboxMessage message) {
    Message amqp = MessageBuilder
        .withBody(message.getPayload().getBytes(StandardCharsets.UTF_8))
        .setContentType("application/cloudevents+json")
        .setMessageId(message.getMessageId())
        .setType(message.getType())
        .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
        .build();
    rabbit.invoke(channel -> {
      channel.send(GarageTopology.EVENTS_EXCHANGE, message.getType(), amqp);
      channel.waitForConfirmsOrDie(CONFIRM_TIMEOUT_MS);
      return null;
    });
  }
}
