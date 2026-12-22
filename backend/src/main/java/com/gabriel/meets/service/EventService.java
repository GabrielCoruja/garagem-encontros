package com.gabriel.meets.service;

import com.gabriel.meets.controller.dto.EventRequestDto;
import com.gabriel.meets.entity.Category;
import com.gabriel.meets.entity.Event;
import com.gabriel.meets.exception.InvalidFieldException;
import com.gabriel.meets.exception.NotFoundException;
import com.gabriel.meets.repository.CategoryRepository;
import com.gabriel.meets.repository.EventRepository;
import com.gabriel.meets.stream.ChangeStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Agenda de encontros.
 */
@Service
public class EventService {

  private final EventRepository events;
  private final CategoryRepository categories;
  private final RegistrationService registrations;
  private final ChangeStream screens;

  /**
   * Monta o serviço.
   *
   * @param events        encontros
   * @param categories    tipos
   * @param registrations inscrições
   * @param screens       telas abertas
   */
  public EventService(EventRepository events, CategoryRepository categories,
      RegistrationService registrations, ChangeStream screens) {
    this.events = events;
    this.categories = categories;
    this.registrations = registrations;
    this.screens = screens;
  }

  /**
   * Lista a agenda.
   *
   * @return os encontros, do mais próximo ao mais distante
   */
  @Transactional(readOnly = true)
  public List<Event> getAll() {
    return events.findAllByOrderByEventDate();
  }

  /**
   * Procura um encontro.
   *
   * @param id número
   * @return o encontro
   */
  @Transactional(readOnly = true)
  public Event find(Long id) {
    return events.findById(id).orElseThrow(EventService::unknownEvent);
  }

  /**
   * Cria um encontro.
   *
   * @param request dados do cartaz
   * @return o encontro criado
   */
  @Transactional
  public Event create(EventRequestDto request) {
    Event event = new Event(request.name().trim(), request.text(), request.eventDate(),
        request.location().trim(), request.capacity(), 0, categoriesOf(request));
    screens.changed();
    return events.save(event);
  }

  /**
   * Muda um encontro. Se o dia mudar, quem pediu carro volta a esperar: a reserva antiga cai e a
   * Locadora procura um carro para o dia novo.
   *
   * @param id      número
   * @param request dados do cartaz
   * @return o encontro
   */
  @Transactional
  public Event update(Long id, EventRequestDto request) {
    Event event = events.findWithLockById(id).orElseThrow(EventService::unknownEvent);
    if (request.capacity() < event.getRegistrations()) {
      throw new InvalidFieldException("capacity", "Capacity must cover the "
          + event.getRegistrations() + " people already registered");
    }
    LocalDate before = event.getDay();
    event.change(request.name().trim(), request.text(), request.eventDate(),
        request.location().trim(), request.capacity(), categoriesOf(request));
    if (!event.getDay().equals(before)) {
      registrations.askForCarsAgain(event);
    }
    screens.changed();
    return event;
  }

  /**
   * Cancela um encontro. As reservas de carro caem junto.
   *
   * @param id número
   */
  @Transactional
  public void remove(Long id) {
    Event event = events.findWithLockById(id).orElseThrow(EventService::unknownEvent);
    registrations.closeAll(event);
    events.delete(event);
    screens.changed();
  }

  private List<Category> categoriesOf(EventRequestDto request) {
    Set<Long> ids = Set.copyOf(request.categoryIds());
    List<Category> found = categories.findAllById(ids);
    if (found.size() != ids.size()) {
      throw new InvalidFieldException("categoryIds", "Unknown category");
    }
    return found;
  }

  private static NotFoundException unknownEvent() {
    return new NotFoundException("Event not found");
  }
}
