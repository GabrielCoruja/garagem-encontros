package com.gabriel.meets.repository;

import com.gabriel.meets.entity.Category;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso aos tipos de encontro.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

  /**
   * Procura pelo nome, sem diferenciar maiúsculas.
   *
   * @param name nome
   * @return o tipo, se existir
   */
  Optional<Category> findByNameIgnoreCase(String name);
}
