package com.gabriel.meets.controller;

import com.gabriel.meets.controller.dto.EventDto;
import com.gabriel.meets.controller.dto.EventRequestDto;
import com.gabriel.meets.controller.dto.RegistrationDto;
import com.gabriel.meets.controller.dto.RegistrationRequestDto;
import com.gabriel.meets.service.EventService;
import com.gabriel.meets.service.RegistrationService;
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
 * Agenda e inscrições. A transação abre aqui para a resposta ser montada com os tipos do
 * encontro ainda ao alcance.
 */
@RestController
@RequestMapping("/events")
public class EventController {

  private final EventService events;
  private final RegistrationService registrations;

  /**
   * Monta o controller.
   *
   * @param events        serviço de encontros
   * @param registrations serviço de inscrições
   */
  public EventController(EventService events, RegistrationService registrations) {
    this.events = events;
    this.registrations = registrations;
  }

  /**
   * Lista a agenda.
   *
   * @return os encontros, do mais próximo ao mais distante
   */
  @GetMapping
  public List<EventDto> getAll() {
    return events.getAll().stream().map(EventDto::fromEntity).toList();
  }

  /**
   * Mostra um encontro.
   *
   * @param id número
   * @return o encontro
   */
  @GetMapping("/{id}")
  @Transactional(readOnly = true)
  public EventDto find(@PathVariable Long id) {
    return EventDto.fromEntity(events.find(id));
  }

  /**
   * Cria um encontro.
   *
   * @param request dados
   * @return o encontro criado
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Transactional
  public EventDto create(@Valid @RequestBody EventRequestDto request) {
    return EventDto.fromEntity(events.create(request));
  }

  /**
   * Muda um encontro.
   *
   * @param id      número
   * @param request dados
   * @return o encontro
   */
  @PutMapping("/{id}")
  @Transactional
  public EventDto update(@PathVariable Long id, @Valid @RequestBody EventRequestDto request) {
    return EventDto.fromEntity(events.update(id, request));
  }

  /**
   * Cancela um encontro.
   *
   * @param id número
   */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void remove(@PathVariable Long id) {
    events.remove(id);
  }

  /**
   * Inscreve alguém.
   *
   * @param id      número do encontro
   * @param request quem vai, e se quer carro
   * @return a inscrição
   */
  @PostMapping("/{id}/registrations")
  @ResponseStatus(HttpStatus.CREATED)
  @Transactional
  public RegistrationDto join(@PathVariable Long id,
      @Valid @RequestBody RegistrationRequestDto request) {
    return RegistrationDto.fromEntity(registrations.join(id, request));
  }
}
