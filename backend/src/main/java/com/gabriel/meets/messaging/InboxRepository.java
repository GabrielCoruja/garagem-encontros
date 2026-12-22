package com.gabriel.meets.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso às mensagens já tratadas.
 */
public interface InboxRepository extends JpaRepository<InboxMessage, String> {

}
