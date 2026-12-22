package com.gabriel.meets.repository;

import com.gabriel.meets.entity.Registration;
import com.gabriel.meets.entity.RegistrationStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/**
 * Acesso às inscrições.
 */
public interface RegistrationRepository extends JpaRepository<Registration, String> {

  /**
   * Diz se este e-mail já está inscrito.
   *
   * @param eventId encontro
   * @param email   e-mail
   * @param status  situação que não conta
   * @return verdadeiro se já houver uma inscrição
   */
  boolean existsByEventIdAndEmailAndStatusNot(Long eventId, String email,
      RegistrationStatus status);

  /**
   * Descobre de qual encontro é uma inscrição, sem carregar a inscrição. A ordem de travar é
   * sempre encontro e depois inscrição: duas pessoas nunca ficam presas uma esperando a outra.
   *
   * @param id número da inscrição
   * @return o número do encontro, se a inscrição existir
   */
  @Query("select r.event.id from Registration r where r.id = :id")
  Optional<Long> findEventIdById(String id);

  /**
   * Lê uma inscrição e segura a linha até o fim da transação.
   *
   * @param id número da inscrição
   * @return a inscrição, se existir
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<Registration> findWithLockById(String id);

  /**
   * Inscrições de um encontro, na ordem em que chegaram, com as linhas presas.
   *
   * @param eventId encontro
   * @return as inscrições
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  List<Registration> findByEventIdOrderByCreatedAt(Long eventId);
}
