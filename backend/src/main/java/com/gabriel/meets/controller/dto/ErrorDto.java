package com.gabriel.meets.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

/**
 * Resposta de erro.
 *
 * @param message o que aconteceu
 * @param errors  erro de cada campo, quando o problema é no preenchimento
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorDto(String message, Map<String, String> errors) {

  /**
   * Erro que se explica só com a frase.
   *
   * @param message a frase
   */
  public ErrorDto(String message) {
    this(message, null);
  }

  /**
   * Erro de preenchimento.
   *
   * @param errors problema de cada campo
   * @return a resposta
   */
  public static ErrorDto ofFields(Map<String, String> errors) {
    return new ErrorDto("Validation failed", errors);
  }
}
