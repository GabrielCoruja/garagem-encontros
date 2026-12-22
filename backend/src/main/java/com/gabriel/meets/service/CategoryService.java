package com.gabriel.meets.service;

import com.gabriel.meets.entity.Category;
import com.gabriel.meets.entity.Event;
import com.gabriel.meets.exception.ConflictException;
import com.gabriel.meets.exception.NotFoundException;
import com.gabriel.meets.repository.CategoryRepository;
import com.gabriel.meets.repository.EventRepository;
import com.gabriel.meets.stream.ChangeStream;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tipos de encontro.
 */
@Service
public class CategoryService {

  private final CategoryRepository categories;
  private final EventRepository events;
  private final ChangeStream screens;

  /**
   * Monta o serviço.
   *
   * @param categories tipos
   * @param events     encontros
   * @param screens    telas abertas
   */
  public CategoryService(CategoryRepository categories, EventRepository events,
      ChangeStream screens) {
    this.categories = categories;
    this.events = events;
    this.screens = screens;
  }

  /**
   * Lista os tipos.
   *
   * @return todos, na ordem em que foram criados
   */
  @Transactional(readOnly = true)
  public List<Category> getAll() {
    return categories.findAll(Sort.by("id"));
  }

  /**
   * Procura um tipo.
   *
   * @param id número
   * @return o tipo
   */
  @Transactional(readOnly = true)
  public Category find(Long id) {
    return categories.findById(id)
        .orElseThrow(() -> new NotFoundException("Category not found"));
  }

  /**
   * Encontros de um tipo.
   *
   * @param id número do tipo
   * @return os encontros
   */
  @Transactional(readOnly = true)
  public List<Event> eventsOf(Long id) {
    return events.findByCategory(id);
  }

  /**
   * Cria um tipo.
   *
   * @param name nome, que não pode repetir
   * @return o tipo criado
   */
  @Transactional
  public Category create(String name) {
    ensureUnique(name, null);
    screens.changed();
    return categories.save(new Category(name.trim()));
  }

  /**
   * Troca o nome de um tipo.
   *
   * @param id   número
   * @param name novo nome
   * @return o tipo
   */
  @Transactional
  public Category rename(Long id, String name) {
    Category category = find(id);
    ensureUnique(name, id);
    category.rename(name.trim());
    screens.changed();
    return category;
  }

  /**
   * Apaga um tipo que nenhum encontro usa.
   *
   * @param id número
   */
  @Transactional
  public void remove(Long id) {
    Category category = find(id);
    if (!events.findByCategory(id).isEmpty()) {
      throw new ConflictException("Category is in use");
    }
    categories.delete(category);
    screens.changed();
  }

  private void ensureUnique(String name, Long except) {
    categories.findByNameIgnoreCase(name.trim())
        .filter(found -> !found.getId().equals(except))
        .ifPresent(found -> {
          throw new ConflictException("Category already exists");
        });
  }
}
