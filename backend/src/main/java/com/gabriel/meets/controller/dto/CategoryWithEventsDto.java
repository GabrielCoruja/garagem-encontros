package com.gabriel.meets.controller.dto;

import com.gabriel.meets.entity.Category;
import com.gabriel.meets.entity.Event;
import java.util.List;

/**
 * Tipo com os encontros dele.
 *
 * @param id     número
 * @param name   nome
 * @param events encontros
 */
public record CategoryWithEventsDto(Long id, String name, List<EventDto> events) {

  /**
   * Junta o tipo e os encontros.
   *
   * @param category tipo gravado
   * @param events   encontros dele
   * @return a resposta
   */
  public static CategoryWithEventsDto of(Category category, List<Event> events) {
    return new CategoryWithEventsDto(category.getId(), category.getName(),
        events.stream().map(EventDto::fromEntity).toList());
  }
}
