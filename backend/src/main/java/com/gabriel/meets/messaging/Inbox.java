package com.gabriel.meets.messaging;

import com.gabriel.meets.messaging.MeetsEvents.CarReserved;
import com.gabriel.meets.messaging.MeetsEvents.CarUnavailable;
import com.gabriel.meets.service.RegistrationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Trata cada mensagem uma vez só. O registro da mensagem e a mudança na inscrição ficam na mesma
 * transação.
 */
@Service
public class Inbox {

  private final InboxRepository repository;
  private final JsonMapper json;
  private final RegistrationService registrations;

  /**
   * Monta a caixa de entrada.
   *
   * @param repository    mensagens já tratadas
   * @param json          conversor de JSON
   * @param registrations inscrições
   */
  public Inbox(InboxRepository repository, JsonMapper json, RegistrationService registrations) {
    this.repository = repository;
    this.json = json;
    this.registrations = registrations;
  }

  /**
   * Lê e trata uma mensagem.
   *
   * @param body mensagem em JSON
   */
  @Transactional
  public void receive(byte[] body) {
    JsonNode envelope = json.readTree(body);
    String id = required(envelope, "id");
    String type = required(envelope, "type");
    if (repository.existsById(id)) {
      return;
    }
    repository.save(new InboxMessage(id, type));
    Conversation.during(envelope.path("correlationid").asString(id),
        () -> handle(type, envelope.path("data")));
  }

  private void handle(String type, JsonNode data) {
    required(data, "registrationId");
    required(data, "date");
    switch (type) {
      case "car.reserved" -> {
        required(data, "licensePlateId");
        registrations.carReserved(json.treeToValue(data, CarReserved.class));
      }
      case "car.unavailable" ->
          registrations.carUnavailable(json.treeToValue(data, CarUnavailable.class));
      default -> throw new IllegalArgumentException("Mensagem desconhecida: " + type);
    }
  }

  private static String required(JsonNode node, String field) {
    String value = node.path(field).asString("");
    if (value.isBlank()) {
      throw new IllegalArgumentException("Mensagem sem " + field);
    }
    return value;
  }
}
