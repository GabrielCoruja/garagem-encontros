package com.gabriel.meets.controller;

import com.gabriel.meets.controller.dto.CategoryDto;
import com.gabriel.meets.controller.dto.CategoryRequestDto;
import com.gabriel.meets.controller.dto.CategoryWithEventsDto;
import com.gabriel.meets.service.CategoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tipos de encontro.
 */
@RestController
@RequestMapping("/categories")
public class CategoryController {

  private final CategoryService categories;

  /**
   * Monta o controller.
   *
   * @param categories serviço de tipos
   */
  public CategoryController(CategoryService categories) {
    this.categories = categories;
  }

  /**
   * Lista os tipos.
   *
   * @return todos
   */
  @GetMapping
  public List<CategoryDto> getAll() {
    return categories.getAll().stream().map(CategoryDto::fromEntity).toList();
  }

  /**
   * Mostra um tipo e os encontros dele.
   *
   * @param id número
   * @return o tipo
   */
  @GetMapping("/{id}")
  @Transactional(readOnly = true)
  public CategoryWithEventsDto find(@PathVariable Long id) {
    return CategoryWithEventsDto.of(categories.find(id), categories.eventsOf(id));
  }

  /**
   * Cria um tipo.
   *
   * @param request dados
   * @return o tipo criado
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CategoryDto create(@Valid @RequestBody CategoryRequestDto request) {
    return CategoryDto.fromEntity(categories.create(request.name()));
  }

  /**
   * Renomeia um tipo.
   *
   * @param id      número
   * @param request dados
   * @return o tipo
   */
  @PutMapping("/{id}")
  public CategoryDto rename(@PathVariable Long id,
      @Valid @RequestBody CategoryRequestDto request) {
    return CategoryDto.fromEntity(categories.rename(id, request.name()));
  }

  /**
   * Apaga um tipo que ninguém usa.
   *
   * @param id número
   */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void remove(@PathVariable Long id) {
    categories.remove(id);
  }
}
