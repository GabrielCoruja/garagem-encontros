package com.gabriel.meets.repository;

import com.gabriel.meets.entity.Event;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/**
 * Acesso aos encontros.
 */
public interface EventRepository extends JpaRepository<Event, Long> {

  /**
   * Agenda completa, com os tipos já carregados em uma consulta só.
   *
   * @return os encontros, do mais próximo ao mais distante
   */
  @EntityGraph(attributePaths = "categories")
  List<Event> findAllByOrderByEventDate();

  /**
   * Encontros de um tipo.
   *
   * @param categoryId tipo
   * @return os encontros, do mais próximo ao mais distante
   */
  @Query("select e from Event e join e.categories c where c.id = :categoryId"
      + " order by e.eventDate")
  List<Event> findByCategory(Long categoryId);

  /**
   * Lê um encontro e segura a linha até o fim da transação. Quem mexe nas vagas passa por aqui.
   *
   * @param id número
   * @return o encontro, se existir
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select e from Event e where e.id = :id")
  Optional<Event> findWithLockById(Long id);
}
