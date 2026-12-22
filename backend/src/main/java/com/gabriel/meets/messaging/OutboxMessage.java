package com.gabriel.meets.messaging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Mensagem que espera na caixa de saída até o RabbitMQ confirmar que recebeu.
 */
@Entity
@Table(name = "outbox")
public class OutboxMessage {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long seq;

  @Column(nullable = false, unique = true, length = 64)
  private String messageId;

  @Column(nullable = false, length = 64)
  private String type;

  @Column(nullable = false, columnDefinition = "text")
  private String payload;

  private Instant sentAt;

  /**
   * Usado pelo JPA.
   */
  protected OutboxMessage() {
  }

  OutboxMessage(String messageId, String type, String payload) {
    this.messageId = messageId;
    this.type = type;
    this.payload = payload;
  }

  void markSent() {
    sentAt = Instant.now();
  }

  public String getMessageId() {
    return messageId;
  }

  public String getType() {
    return type;
  }

  public String getPayload() {
    return payload;
  }

  public Instant getSentAt() {
    return sentAt;
  }
}
