package com.gabriel.meets.messaging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.Instant;
import org.springframework.data.domain.Persistable;

/**
 * Mensagem já tratada. A chave primária é o id dela: se duas cópias chegarem ao mesmo tempo, o
 * banco recusa a segunda e a transação inteira volta atrás.
 */
@Entity
@Table(name = "inbox")
public class InboxMessage implements Persistable<String> {

  @Id
  @Column(length = 64)
  private String id;

  @Column(nullable = false, length = 64)
  private String type;

  @Column(nullable = false)
  private Instant receivedAt = Instant.now();

  /**
   * Usado pelo JPA.
   */
  protected InboxMessage() {
  }

  InboxMessage(String id, String type) {
    this.id = id;
    this.type = type;
  }

  @Override
  public String getId() {
    return id;
  }

  /** Sempre insere, nunca atualiza: assim a repetição vira erro em vez de passar em silêncio. */
  @Override
  @Transient
  public boolean isNew() {
    return true;
  }

  public String getType() {
    return type;
  }

  public Instant getReceivedAt() {
    return receivedAt;
  }
}
