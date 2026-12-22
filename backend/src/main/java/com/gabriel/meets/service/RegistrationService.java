package com.gabriel.meets.service;

import com.gabriel.meets.controller.dto.RegistrationRequestDto;
import com.gabriel.meets.entity.Event;
import com.gabriel.meets.entity.Registration;
import com.gabriel.meets.entity.RegistrationStatus;
import com.gabriel.meets.exception.ConflictException;
import com.gabriel.meets.exception.NotFoundException;
import com.gabriel.meets.messaging.MeetsEvents.CarReserved;
import com.gabriel.meets.messaging.MeetsEvents.CarUnavailable;
import com.gabriel.meets.messaging.MeetsEvents.RegistrationCancelled;
import com.gabriel.meets.messaging.MeetsEvents.RegistrationCreated;
import com.gabriel.meets.messaging.Outbox;
import com.gabriel.meets.repository.EventRepository;
import com.gabriel.meets.repository.RegistrationRepository;
import com.gabriel.meets.stream.ChangeStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Inscrições. A vaga é garantida na hora, aqui. O carro depende da Locadora, e a resposta dela
 * chega depois, por mensagem.
 */
@Service
public class RegistrationService {

  private final RegistrationRepository registrations;
  private final EventRepository events;
  private final Outbox outbox;
  private final ChangeStream screens;

  /**
   * Monta o serviço.
   *
   * @param registrations inscrições
   * @param events        encontros
   * @param outbox        caixa de saída das mensagens
   * @param screens       telas abertas
   */
  public RegistrationService(RegistrationRepository registrations, EventRepository events,
      Outbox outbox, ChangeStream screens) {
    this.registrations = registrations;
    this.events = events;
    this.outbox = outbox;
    this.screens = screens;
  }

  /**
   * Inscreve alguém. A linha do encontro fica presa enquanto a vaga é conferida e ocupada.
   *
   * @param eventId encontro
   * @param request quem vai, e se quer carro
   * @return a inscrição
   */
  @Transactional
  public Registration join(Long eventId, RegistrationRequestDto request) {
    Event event = events.findWithLockById(eventId)
        .orElseThrow(() -> new NotFoundException("Event not found"));
    if (event.getEventDate().isBefore(LocalDateTime.now())) {
      throw new ConflictException("Event already happened");
    }
    if (event.isFull()) {
      throw new ConflictException("Event is full");
    }
    String email = request.email().trim().toLowerCase(Locale.ROOT);
    if (registrations.existsByEventIdAndEmailAndStatusNot(eventId, email,
        RegistrationStatus.CANCELLED)) {
      throw new ConflictException("Email already registered for this event");
    }
    event.takePlace();
    Registration registration = registrations.save(new Registration(event,
        request.attendeeName().trim(), email, request.needsCar(), request.preferredCategory()));
    announce(registration);
    return registration;
  }

  /**
   * Procura uma inscrição.
   *
   * @param id número
   * @return a inscrição
   */
  @Transactional(readOnly = true)
  public Registration find(String id) {
    return registrations.findById(id).orElseThrow(RegistrationService::unknownRegistration);
  }

  /**
   * Desiste de uma inscrição. Desistir duas vezes dá no mesmo.
   *
   * @param id número
   */
  @Transactional
  public void leave(String id) {
    Event event = registrations.findEventIdById(id).flatMap(events::findWithLockById)
        .orElseThrow(RegistrationService::unknownRegistration);
    registrations.findWithLockById(id)
        .filter(registration -> registration.getStatus() != RegistrationStatus.CANCELLED)
        .ifPresent(registration -> {
          registration.cancel();
          event.freePlace();
          releaseCar(registration);
        });
  }

  /**
   * A Locadora separou um carro. Se a pessoa desistiu enquanto a resposta viajava, o aviso é
   * publicado de novo para a reserva cair.
   *
   * @param answer resposta da Locadora
   */
  @Transactional
  public void carReserved(CarReserved answer) {
    registrations.findWithLockById(answer.registrationId()).ifPresent(registration -> {
      if (registration.getStatus() == RegistrationStatus.CANCELLED) {
        releaseCar(registration);
      } else if (expects(registration, answer.date())) {
        registration.giveCar(answer.licensePlateId(), answer.carName());
        screens.changed();
      }
    });
  }

  /**
   * Não havia carro livre.
   *
   * @param answer resposta da Locadora
   */
  @Transactional
  public void carUnavailable(CarUnavailable answer) {
    Optional<Registration> waiting = registrations.findWithLockById(answer.registrationId())
        .filter(registration -> expects(registration, answer.date()));
    waiting.ifPresent(registration -> {
      registration.goWithoutCar(answer.reason());
      screens.changed();
    });
  }

  /**
   * O encontro mudou de dia: solta as reservas antigas e pede de novo.
   *
   * @param event encontro, já com o dia novo
   */
  @Transactional
  public void askForCarsAgain(Event event) {
    registrations.findByEventIdOrderByCreatedAt(event.getId()).stream()
        .filter(Registration::isNeedsCar)
        .filter(registration -> registration.getStatus() != RegistrationStatus.CANCELLED)
        .forEach(registration -> {
          registration.waitForCarAgain();
          releaseCar(registration);
          announce(registration);
        });
  }

  /**
   * O encontro vai deixar de existir: avisa a Locadora e apaga as inscrições.
   *
   * @param event encontro
   */
  @Transactional
  public void closeAll(Event event) {
    List<Registration> all = registrations.findByEventIdOrderByCreatedAt(event.getId());
    all.stream()
        .filter(registration -> registration.getStatus() != RegistrationStatus.CANCELLED)
        .forEach(this::releaseCar);
    registrations.deleteAll(all);
  }

  /** Uma resposta sobre outro dia é antiga: o encontro mudou de data e a certa ainda vem. */
  private static boolean expects(Registration registration, String date) {
    return registration.getStatus() == RegistrationStatus.WAITING_CAR
        && registration.getEvent().getDay().toString().equals(date);
  }

  private void announce(Registration registration) {
    Event event = registration.getEvent();
    outbox.publish("registration.created", new RegistrationCreated(registration.getId(),
        event.getId(), event.getName(), event.getDay().toString(),
        registration.getAttendeeName(), registration.isNeedsCar(),
        registration.getPreferredCategory()));
  }

  private void releaseCar(Registration registration) {
    outbox.publish("registration.cancelled", new RegistrationCancelled(registration.getId()));
  }

  private static NotFoundException unknownRegistration() {
    return new NotFoundException("Registration not found");
  }
}
