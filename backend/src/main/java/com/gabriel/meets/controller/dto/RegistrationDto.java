package com.gabriel.meets.controller.dto;

import com.gabriel.meets.entity.Registration;
import com.gabriel.meets.entity.RegistrationStatus;
import java.time.Instant;

/**
 * Inscrição como aparece no ingresso.
 *
 * @param id                número completo, que funciona como senha
 * @param eventId           número do encontro
 * @param attendeeName      quem vai
 * @param email             e-mail
 * @param needsCar          se pediu carro
 * @param preferredCategory tipo pedido
 * @param status            etapa
 * @param car               carro separado, ou nulo
 * @param reason            por que ficou sem carro
 * @param createdAt         quando se inscreveu
 * @param event             encontro
 */
public record RegistrationDto(String id, Long eventId, String attendeeName, String email,
    boolean needsCar, String preferredCategory, RegistrationStatus status, CarDto car,
    String reason, Instant createdAt, EventDto event) {

  /**
   * Carro separado para a pessoa.
   *
   * @param licensePlateId placa
   * @param name           nome
   */
  public record CarDto(String licensePlateId, String name) {

  }

  /**
   * Converte a inscrição.
   *
   * @param registration inscrição gravada
   * @return a resposta
   */
  public static RegistrationDto fromEntity(Registration registration) {
    CarDto car = registration.getLicensePlateId() == null ? null
        : new CarDto(registration.getLicensePlateId(), registration.getCarName());
    return new RegistrationDto(registration.getId(), registration.getEvent().getId(),
        registration.getAttendeeName(), registration.getEmail(), registration.isNeedsCar(),
        registration.getPreferredCategory(), registration.getStatus(), car,
        registration.getReason(), registration.getCreatedAt(),
        EventDto.fromEntity(registration.getEvent()));
  }
}
