package com.gabriel.meets.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Persistable;

/**
 * Inscrição de uma pessoa. O número é sorteado e funciona como o ingresso dela.
 */
@Entity
@Table(name = "registrations")
public class Registration implements Persistable<String> {

  @Id
  @Column(length = 36)
  private String id = UUID.randomUUID().toString();

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "event_id")
  private Event event;

  @Column(nullable = false)
  private String attendeeName;

  @Column(nullable = false)
  private String email;

  @Column(nullable = false)
  private boolean needsCar;

  @Column(length = 20)
  private String preferredCategory;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private RegistrationStatus status;

  @Column(length = 20)
  private String licensePlateId;

  @Column(length = 60)
  private String carName;

  private String reason;

  @Column(nullable = false)
  private Instant createdAt = Instant.now();

  @Transient
  private boolean stored;

  /**
   * Usado pelo JPA.
   */
  protected Registration() {
  }

  /**
   * Inscreve alguém.
   *
   * @param event             encontro
   * @param attendeeName      nome
   * @param email             e-mail
   * @param needsCar          se quer um carro da Locadora
   * @param preferredCategory tipo de carro preferido, ou nulo para qualquer um
   */
  public Registration(Event event, String attendeeName, String email, boolean needsCar,
      String preferredCategory) {
    this.event = event;
    this.attendeeName = attendeeName;
    this.email = email;
    this.needsCar = needsCar;
    this.preferredCategory = needsCar ? preferredCategory : null;
    this.status = needsCar ? RegistrationStatus.WAITING_CAR : RegistrationStatus.CONFIRMED;
  }

  /**
   * A Locadora separou um carro.
   *
   * @param plate placa
   * @param name  nome do carro
   */
  public void giveCar(String plate, String name) {
    licensePlateId = plate;
    carName = name;
    status = RegistrationStatus.CONFIRMED;
  }

  /**
   * Não havia carro. A pessoa continua inscrita.
   *
   * @param why motivo dado pela Locadora
   */
  public void goWithoutCar(String why) {
    reason = why;
    status = RegistrationStatus.WITHOUT_CAR;
  }

  /**
   * Volta a esperar, porque o encontro mudou de dia.
   */
  public void waitForCarAgain() {
    licensePlateId = null;
    carName = null;
    reason = null;
    status = RegistrationStatus.WAITING_CAR;
  }

  /**
   * Encerra a inscrição.
   */
  public void cancel() {
    status = RegistrationStatus.CANCELLED;
  }

  @Override
  public String getId() {
    return id;
  }

  /** O id nasce no código, então é preciso contar ao JPA se a inscrição já está no banco. */
  @Override
  public boolean isNew() {
    return !stored;
  }

  @PostLoad
  @PostPersist
  void markStored() {
    stored = true;
  }

  public Event getEvent() {
    return event;
  }

  public String getAttendeeName() {
    return attendeeName;
  }

  public String getEmail() {
    return email;
  }

  public boolean isNeedsCar() {
    return needsCar;
  }

  public String getPreferredCategory() {
    return preferredCategory;
  }

  public RegistrationStatus getStatus() {
    return status;
  }

  public String getLicensePlateId() {
    return licensePlateId;
  }

  public String getCarName() {
    return carName;
  }

  public String getReason() {
    return reason;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
