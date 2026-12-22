package com.gabriel.meets.messaging;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Envelope no formato CloudEvents 1.0.
 *
 * @param specversion     versão do formato
 * @param id              número da mensagem, usado para ignorar repetição
 * @param source          quem publicou
 * @param type            tipo, igual à chave de roteamento
 * @param time            quando aconteceu
 * @param datacontenttype formato do conteúdo
 * @param correlationid   id da conversa
 * @param data            conteúdo
 */
public record Envelope(
    String specversion,
    String id,
    String source,
    String type,
    Instant time,
    String datacontenttype,
    String correlationid,
    Object data
) {

  static Envelope of(String type, Object data) {
    String id = UUID.randomUUID().toString();
    return new Envelope("1.0", id, "/garagem/" + GarageTopology.SERVICE, type,
        Instant.now().truncatedTo(ChronoUnit.MILLIS), "application/json",
        Conversation.idOr(id), data);
  }
}
