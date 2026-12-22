package com.gabriel.meets.messaging;

/**
 * Conteúdo das mensagens que os Encontros leem e publicam. O contrato completo está no
 * repositório garagem-central, em contratos/eventos.schema.json.
 */
public final class MeetsEvents {

  private MeetsEvents() {
  }

  // ---------- Publicadas ----------

  /**
   * Inscrição nova (registration.created). O e-mail da pessoa não vai junto: a Locadora não
   * precisa dele.
   *
   * @param registrationId    número da inscrição
   * @param eventId           número do encontro
   * @param eventName         nome do encontro
   * @param date              dia, como 2027-01-02
   * @param attendeeName      quem vai
   * @param needsCar          se quer um carro
   * @param preferredCategory tipo preferido, ou nulo
   */
  public record RegistrationCreated(String registrationId, Long eventId, String eventName,
      String date, String attendeeName, boolean needsCar, String preferredCategory) {

  }

  /**
   * A reserva do carro pode cair (registration.cancelled).
   *
   * @param registrationId número da inscrição
   */
  public record RegistrationCancelled(String registrationId) {

  }

  // ---------- Lidas ----------

  /**
   * A Locadora separou um carro (car.reserved).
   *
   * @param registrationId número da inscrição
   * @param licensePlateId placa
   * @param carName        nome do carro
   * @param date           dia da reserva
   */
  public record CarReserved(String registrationId, String licensePlateId, String carName,
      String date) {

  }

  /**
   * Não havia carro (car.unavailable).
   *
   * @param registrationId número da inscrição
   * @param date           dia pedido
   * @param reason         motivo
   */
  public record CarUnavailable(String registrationId, String date, String reason) {

  }
}
