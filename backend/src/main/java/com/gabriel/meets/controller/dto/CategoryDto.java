package com.gabriel.meets.controller.dto;

import com.gabriel.meets.entity.Category;

/**
 * Tipo de encontro.
 *
 * @param id   número
 * @param name nome
 */
public record CategoryDto(Long id, String name) {

  /**
   * Converte o tipo.
   *
   * @param category tipo gravado
   * @return a resposta
   */
  public static CategoryDto fromEntity(Category category) {
    return new CategoryDto(category.getId(), category.getName());
  }
}
