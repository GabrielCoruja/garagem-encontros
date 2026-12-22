package com.gabriel.meets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gabriel.meets.entity.Category;
import com.gabriel.meets.entity.Event;
import com.gabriel.meets.messaging.Inbox;
import com.gabriel.meets.messaging.InboxRepository;
import com.gabriel.meets.messaging.OutboxRepository;
import com.gabriel.meets.repository.CategoryRepository;
import com.gabriel.meets.repository.EventRepository;
import com.gabriel.meets.repository.RegistrationRepository;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Encontros")
class MeetsFlowTest {

  private static final LocalDate DAY = LocalDate.now().plusDays(10);

  @Autowired
  private MockMvc mvc;
  @Autowired
  private JsonMapper json;
  @Autowired
  private Inbox inbox;
  @Autowired
  private InboxRepository inboxRepository;
  @Autowired
  private OutboxRepository outbox;
  @Autowired
  private RegistrationRepository registrations;
  @Autowired
  private EventRepository events;
  @Autowired
  private CategoryRepository categories;

  private Category trackDay;
  private Category trip;
  private Event event;

  @BeforeEach
  void cleanDatabase() {
    outbox.deleteAll();
    inboxRepository.deleteAllInBatch();
    registrations.deleteAll();
    events.deleteAll();
    categories.deleteAll();
    trackDay = categories.save(new Category("Track day"));
    trip = categories.save(new Category("Passeio"));
    event = events.save(new Event("Track day de verão", "Pista livre.", DAY.atTime(8, 0),
        "Autódromo da Serra", 3, 1, List.of(trackDay)));
  }

  private String join(String name, String more) throws Exception {
    String answer = mvc.perform(post("/events/" + event.getId() + "/registrations")
            .contentType(MediaType.APPLICATION_JSON).content(person(name, more)))
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    return json.readTree(answer).path("id").asString();
  }

  private static String person(String name, String more) {
    return "{\"attendeeName\":\"" + name + "\",\"email\":\"" + name + "@email.com\"" + more + "}";
  }

  private static String poster(LocalDate day, int capacity, Long category) {
    return "{\"name\":\"Noite dos cupês\",\"eventDate\":\"" + day + "T20:00:00\",\"location\":"
        + "\"Autódromo da Serra\",\"capacity\":" + capacity + ",\"categoryIds\":[" + category
        + "]}";
  }

  private void deliver(String type, Map<String, ?> data) {
    inbox.receive(json.writeValueAsString(Map.of("specversion", "1.0", "id",
        UUID.randomUUID().toString(), "type", type, "correlationid", "c1", "data", data))
        .getBytes(StandardCharsets.UTF_8));
  }

  private void carFor(String id, LocalDate day) {
    deliver("car.reserved", Map.of("registrationId", id, "licensePlateId", "YZA-3456", "carName",
        "Maverick", "date", day.toString()));
  }

  private JsonNode ticket(String id) throws Exception {
    return json.readTree(mvc.perform(get("/registrations/" + id)).andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8));
  }

  private List<JsonNode> published() {
    return outbox.findTop50BySentAtIsNullOrderBySeqAsc().stream()
        .map(message -> json.readTree(message.getPayload())).toList();
  }

  private List<String> publishedTypes() {
    return published().stream().map(message -> message.path("type").asString()).toList();
  }

  @Test
  @DisplayName("Agenda com vagas, inscritos e tipos")
  void listsTheAgenda() throws Exception {
    mvc.perform(get("/events")).andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].capacity").value(3))
        .andExpect(jsonPath("$[0].registrations").value(1))
        .andExpect(jsonPath("$[0].eventDate").value(DAY + "T08:00:00"))
        .andExpect(jsonPath("$[0].categories[0].name").value("Track day"));
  }

  @Test
  @DisplayName("Inscrição sem carro é confirmada na hora, e o e-mail não sai daqui")
  void joinsWithoutCar() throws Exception {
    String id = join("Marina", "");

    assertThat(ticket(id).path("status").asString()).isEqualTo("CONFIRMED");
    assertThat(ticket(id).path("event").path("registrations").asInt()).isEqualTo(2);
    JsonNode message = published().getFirst();
    assertThat(message.path("data").path("needsCar").asBoolean()).isFalse();
    assertThat(message.path("data").path("date").asString()).isEqualTo(DAY.toString());
    assertThat(message.toString()).doesNotContain("@email.com");
  }

  @Test
  @DisplayName("Inscrição com carro espera a Locadora, e a resposta confirma")
  void joinsWithCar() throws Exception {
    String id = join("Marina", ",\"needsCar\":true,\"preferredCategory\":\"coupe\"");
    assertThat(ticket(id).path("status").asString()).isEqualTo("WAITING_CAR");

    carFor(id, DAY);
    assertThat(ticket(id).path("status").asString()).isEqualTo("CONFIRMED");
    assertThat(ticket(id).path("car").path("name").asString()).isEqualTo("Maverick");
  }

  @Test
  @DisplayName("Sem carro livre, a vaga continua e o motivo aparece")
  void staysWithoutCar() throws Exception {
    String id = join("Marina", ",\"needsCar\":true");
    deliver("car.unavailable", Map.of("registrationId", id, "date", DAY.toString(), "reason",
        "Nenhum carro livre nessa data"));

    assertThat(ticket(id).path("status").asString()).isEqualTo("WITHOUT_CAR");
    assertThat(ticket(id).path("reason").asString()).isEqualTo("Nenhum carro livre nessa data");
  }

  @Test
  @DisplayName("A última vaga vai para uma pessoa só, mesmo com várias tentando juntas")
  void protectsTheLastPlace() throws Exception {
    join("Marina", "");
    List<Callable<Integer>> rush = new ArrayList<>();
    for (String name : List.of("Leonardo", "Joana", "Tomás", "Beatriz")) {
      rush.add(() -> mvc.perform(post("/events/" + event.getId() + "/registrations")
              .contentType(MediaType.APPLICATION_JSON)
              .content(person(name, "").replace("Tomás@", "tomas@")))
          .andReturn().getResponse().getStatus());
    }
    List<Integer> answers = new ArrayList<>();
    try (ExecutorService together = Executors.newFixedThreadPool(rush.size())) {
      for (Future<Integer> answer : together.invokeAll(rush)) {
        answers.add(answer.get());
      }
    }
    assertThat(answers).containsExactlyInAnyOrder(201, 409, 409, 409);
    assertThat(events.findById(event.getId()).orElseThrow().getRegistrations()).isEqualTo(3);
  }

  @Test
  @DisplayName("O mesmo e-mail não entra duas vezes, a não ser que tenha desistido")
  void refusesRepeatedEmail() throws Exception {
    String id = join("Marina", "");
    mvc.perform(post("/events/" + event.getId() + "/registrations")
            .contentType(MediaType.APPLICATION_JSON)
            .content(person("Marina", "").replace("Marina@", "MARINA@")))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.message").value("Email already registered for this event"));

    mvc.perform(delete("/registrations/" + id)).andExpect(status().isNoContent());
    join("Marina", "");
  }

  @Test
  @DisplayName("Desistir libera a vaga e o carro, uma vez só")
  void leaves() throws Exception {
    String id = join("Marina", ",\"needsCar\":true");
    carFor(id, DAY);
    mvc.perform(delete("/registrations/" + id)).andExpect(status().isNoContent());
    mvc.perform(delete("/registrations/" + id)).andExpect(status().isNoContent());

    assertThat(ticket(id).path("status").asString()).isEqualTo("CANCELLED");
    assertThat(ticket(id).path("event").path("registrations").asInt()).isEqualTo(1);
    assertThat(publishedTypes())
        .containsExactly("registration.created", "registration.cancelled");
  }

  @Test
  @DisplayName("O carro chegou depois da desistência: avisa de novo, para a reserva cair")
  void returnsLateCars() throws Exception {
    String id = join("Marina", ",\"needsCar\":true");
    mvc.perform(delete("/registrations/" + id)).andExpect(status().isNoContent());
    carFor(id, DAY);

    assertThat(ticket(id).path("status").asString()).isEqualTo("CANCELLED");
    assertThat(publishedTypes()).containsExactly("registration.created",
        "registration.cancelled", "registration.cancelled");
  }

  @Test
  @DisplayName("Mudou o dia: a reserva antiga cai, e só vale a resposta do dia novo")
  void asksAgainWhenTheDayChanges() throws Exception {
    String id = join("Marina", ",\"needsCar\":true");
    LocalDate later = DAY.plusDays(7);
    mvc.perform(put("/events/" + event.getId()).contentType(MediaType.APPLICATION_JSON)
            .content(poster(later, 40, trip.getId())))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.categories[0].name").value("Passeio"));
    assertThat(publishedTypes()).containsExactly("registration.created",
        "registration.cancelled", "registration.created");
    assertThat(published().getLast().path("data").path("date").asString())
        .isEqualTo(later.toString());

    carFor(id, DAY);
    assertThat(ticket(id).path("status").asString()).isEqualTo("WAITING_CAR");
    carFor(id, later);
    assertThat(ticket(id).path("status").asString()).isEqualTo("CONFIRMED");
  }

  @Test
  @DisplayName("Cancelar o encontro solta os carros e apaga as inscrições")
  void removesEvents() throws Exception {
    String id = join("Marina", ",\"needsCar\":true");
    mvc.perform(delete("/events/" + event.getId())).andExpect(status().isNoContent());

    mvc.perform(get("/events/" + event.getId())).andExpect(status().isNotFound());
    mvc.perform(get("/registrations/" + id)).andExpect(status().isNotFound());
    assertThat(publishedTypes())
        .containsExactly("registration.created", "registration.cancelled");
  }

  @Test
  @DisplayName("Cria encontro, e confere o que vem errado")
  void validatesEvents() throws Exception {
    mvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON)
            .content(poster(DAY, 30, trackDay.getId())))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.registrations").value(0))
        .andExpect(jsonPath("$.description").value(""));

    mvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Validation failed"))
        .andExpect(jsonPath("$.errors.eventDate").value("Event date is required"))
        .andExpect(jsonPath("$.errors.capacity").value("Capacity must be at least 1"));

    mvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON)
            .content(poster(DAY, 30, 999L)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.categoryIds").value("Unknown category"));

    join("Marina", "");
    mvc.perform(put("/events/" + event.getId()).contentType(MediaType.APPLICATION_JSON)
            .content(poster(DAY, 1, trackDay.getId())))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.capacity")
            .value("Capacity must cover the 2 people already registered"));
  }

  @ParameterizedTest
  @CsvSource({"Bia, bia@email.com, sedan, 201", "Bi, bia@email.com, sedan, 400",
      "Bia, sem-arroba, sedan, 400", "Bia, bia@email.com, nave, 400"})
  @DisplayName("Confere nome, e-mail e tipo de carro")
  void validatesPeople(String name, String email, String category, int expected)
      throws Exception {
    mvc.perform(post("/events/" + event.getId() + "/registrations")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(Map.of("attendeeName", name, "email", email,
                "needsCar", true, "preferredCategory", category))))
        .andExpect(status().is(expected));
  }

  @Test
  @DisplayName("Tipos: não repetem, e não somem enquanto um encontro usa")
  void managesCategories() throws Exception {
    mvc.perform(post("/categories").contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"track DAY\"}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.message").value("Category already exists"));
    mvc.perform(put("/categories/" + trackDay.getId()).contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Track Day\"}"))
        .andExpect(status().isOk());
    mvc.perform(get("/categories/" + trackDay.getId()))
        .andExpect(jsonPath("$.events[0].name").value("Track day de verão"));
    mvc.perform(delete("/categories/" + trackDay.getId())).andExpect(status().isConflict());
    mvc.perform(delete("/categories/" + trip.getId())).andExpect(status().isNoContent());
    mvc.perform(get("/categories")).andExpect(jsonPath("$.length()").value(1));
  }

  @Test
  @DisplayName("Mensagem que ninguém entende dá erro e não deixa rastro")
  void brokenMessages() {
    assertThatThrownBy(() -> deliver("car.reserved", Map.of("carName", "Opala")))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(inboxRepository.count()).isZero();
  }

  @Test
  @DisplayName("Tudo o que os Encontros publicam respeita o contrato da garagem")
  void followsTheContract() throws Exception {
    String id = join("Marina", ",\"needsCar\":true,\"preferredCategory\":\"van\"");
    join("Leonardo", "");
    mvc.perform(delete("/registrations/" + id)).andExpect(status().isNoContent());

    Schema contract;
    try (InputStream file = getClass().getResourceAsStream("/garage-events.schema.json")) {
      contract = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
          .getSchema(file);
    }
    assertThat(published()).hasSize(3).allSatisfy(message ->
        assertThat(contract.validate(message.toString(), InputFormat.JSON)).isEmpty());
  }
}
