package com.gabriel.meets.controller.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Dados para criar ou mudar um encontro.
 *
 * @param name        nome
 * @param description texto, opcional
 * @param eventDate   dia e hora
 * @param location    lugar
 * @param capacity    vagas
 * @param categoryIds tipos
 */
public record EventRequestDto(
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 255, message = "Name must have at least 3 characters")
    String name,

    @Size(max = 1000, message = "Description must have at most 1000 characters")
    String description,

    @NotNull(message = "Event date is required")
    @Future(message = "Event date must be in the future")
    LocalDateTime eventDate,

    @NotBlank(message = "Location is required")
    @Size(max = 255, message = "Location must have at most 255 characters")
    String location,

    @NotNull(message = "Capacity must be at least 1")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 100_000, message = "Capacity must be at most 100000")
    Integer capacity,

    @NotEmpty(message = "At least one category must be provided")
    List<@NotNull(message = "Unknown category") Long> categoryIds
) {

  /**
   * Texto do cartaz, que pode ficar vazio.
   *
   * @return o texto sem espaços nas pontas
   */
  public String text() {
    return description == null ? "" : description.trim();
  }
}
