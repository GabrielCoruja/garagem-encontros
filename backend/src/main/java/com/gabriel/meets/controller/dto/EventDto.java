package com.gabriel.meets.controller.dto;

import com.gabriel.meets.entity.Event;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Encontro como aparece no cartaz.
 *
 * @param id            número
 * @param name          nome
 * @param description   texto
 * @param eventDate     dia e hora
 * @param location      lugar
 * @param capacity      vagas
 * @param registrations inscritos
 * @param categories    tipos
 */
public record EventDto(Long id, String name, String description, LocalDateTime eventDate,
    String location, int capacity, int registrations, List<CategoryDto> categories) {

  /**
   * Converte o encontro.
   *
   * @param event encontro gravado
   * @return a resposta
   */
  public static EventDto fromEntity(Event event) {
    return new EventDto(event.getId(), event.getName(), event.getDescription(),
        event.getEventDate(), event.getLocation(), event.getCapacity(),
        event.getRegistrations(),
        event.getCategories().stream().map(CategoryDto::fromEntity).toList());
  }
}
