package com.gabriel.meets.messaging;

import com.gabriel.meets.stream.ChangeStream;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Caixa de saída. A mensagem é gravada na mesma transação da mudança que a causou: ou as duas
 * ficam, ou nenhuma fica. O envio vem depois, no {@link OutboxRelay}.
 */
@Component
public class Outbox {

  private final OutboxRepository repository;
  private final JsonMapper json;
  private final ChangeStream screens;

  /**
   * Monta a caixa de saída.
   *
   * @param repository onde as mensagens esperam
   * @param json       conversor para JSON
   * @param screens    telas abertas, que também são avisadas
   */
  public Outbox(OutboxRepository repository, JsonMapper json, ChangeStream screens) {
    this.repository = repository;
    this.json = json;
    this.screens = screens;
  }

  /**
   * Escreve uma mensagem. Só funciona dentro de uma transação.
   *
   * @param type tipo da mensagem
   * @param data conteúdo
   */
  @Transactional(propagation = Propagation.MANDATORY)
  public void publish(String type, Object data) {
    Envelope envelope = Envelope.of(type, data);
    repository.save(new OutboxMessage(envelope.id(), type, json.writeValueAsString(envelope)));
    screens.changed();
  }
}
