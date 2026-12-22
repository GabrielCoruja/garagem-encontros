package com.gabriel.meets.messaging;

import java.util.ArrayList;
import java.util.List;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarable;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Filas dos Encontros. Recusada, a mensagem passa por meets.retry, espera e volta para
 * meets.inbox. Depois da última tentativa ela fica em meets.dead.
 */
@Configuration
public class GarageTopology {

  /** Nome deste sistema nas filas. */
  public static final String SERVICE = "meets";
  /** Exchange em que todos publicam. */
  public static final String EVENTS_EXCHANGE = "garage.events";
  /** Exchange das mensagens que vão esperar. */
  public static final String RETRY_EXCHANGE = "garage.retry";
  /** Exchange das mensagens que falharam de vez. */
  public static final String DEAD_EXCHANGE = "garage.dead";
  /** Fila de chegada. */
  public static final String INBOX_QUEUE = SERVICE + ".inbox";
  /** Fila de espera. */
  public static final String RETRY_QUEUE = SERVICE + ".retry";
  /** Fila de erros. */
  public static final String DEAD_QUEUE = SERVICE + ".dead";
  /** Quantas vezes tentar antes de desistir. */
  public static final int MAX_ATTEMPTS = 3;

  private static final int RETRY_DELAY_MS = 5_000;
  private static final List<String> LISTENS_TO =
      List.of("car.reserved", "car.unavailable");

  /**
   * Declara tudo ao conectar. Declarar de novo não muda nada.
   *
   * @return exchanges, filas e ligações
   */
  @Bean
  public Declarables garageDeclarables() {
    final TopicExchange events = new TopicExchange(EVENTS_EXCHANGE);
    final DirectExchange retryExchange = new DirectExchange(RETRY_EXCHANGE);
    final DirectExchange deadExchange = new DirectExchange(DEAD_EXCHANGE);
    final Queue inbox = QueueBuilder.durable(INBOX_QUEUE)
        .deadLetterExchange(RETRY_EXCHANGE)
        .deadLetterRoutingKey(SERVICE)
        .build();
    final Queue retry = QueueBuilder.durable(RETRY_QUEUE)
        .ttl(RETRY_DELAY_MS)
        .deadLetterExchange("")
        .deadLetterRoutingKey(INBOX_QUEUE)
        .build();
    final Queue dead = QueueBuilder.durable(DEAD_QUEUE).build();

    List<Declarable> all = new ArrayList<>();
    all.add(events);
    all.add(retryExchange);
    all.add(deadExchange);
    all.add(inbox);
    all.add(retry);
    all.add(dead);
    all.add(BindingBuilder.bind(retry).to(retryExchange).with(SERVICE));
    all.add(BindingBuilder.bind(dead).to(deadExchange).with(SERVICE));
    LISTENS_TO.forEach(type -> all.add(BindingBuilder.bind(inbox).to(events).with(type)));
    return new Declarables(all);
  }
}
