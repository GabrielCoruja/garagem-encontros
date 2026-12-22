package com.gabriel.meets.messaging;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso à caixa de saída.
 */
public interface OutboxRepository extends JpaRepository<OutboxMessage, Long> {

  /**
   * Mensagens que ainda não saíram, na ordem em que foram escritas.
   *
   * @return até 50 mensagens
   */
  List<OutboxMessage> findTop50BySentAtIsNullOrderBySeqAsc();
}
