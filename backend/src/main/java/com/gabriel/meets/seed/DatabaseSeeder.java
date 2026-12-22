package com.gabriel.meets.seed;

import com.gabriel.meets.entity.Category;
import com.gabriel.meets.entity.Event;
import com.gabriel.meets.repository.CategoryRepository;
import com.gabriel.meets.repository.EventRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Agenda de exemplo. Só entra em um banco vazio, e as datas contam a partir de hoje.
 */
@Profile("!test")
@Component
public class DatabaseSeeder implements CommandLineRunner {

  private final CategoryRepository categories;
  private final EventRepository events;

  /**
   * Monta o carregador.
   *
   * @param categories tipos
   * @param events     encontros
   */
  public DatabaseSeeder(CategoryRepository categories, EventRepository events) {
    this.categories = categories;
    this.events = events;
  }

  @Override
  @Transactional
  public void run(String... args) {
    if (categories.count() > 0 || events.count() > 0) {
      return;
    }
    final Category trackDay = categories.save(new Category("Track day"));
    final Category dragRace = categories.save(new Category("Arrancada"));
    final Category meet = categories.save(new Category("Encontro"));
    final Category trip = categories.save(new Category("Passeio"));
    final Category show = categories.save(new Category("Exposição"));

    save("Track day de verão", "Pista livre em baterias de 20 minutos, com instrutor na primeira"
        + " volta. Capacete obrigatório, e temos para emprestar.",
        11, 8, "Autódromo da Serra", 40, 31, trackDay);
    save("Domingo dos clássicos", "Café na praça e carros de todas as épocas. Quem converteu"
        + " para elétrico mostra como fez.",
        19, 9, "Praça da Estação Velha", 120, 64, meet);
    save("Arrancada silenciosa", "201 metros, dois carros por vez e nenhum ronco. Só o pneu e o"
        + " cronômetro.",
        33, 19, "Pista do Aeroclube", 24, 22, dragRace);
    save("Subida da serra", "118 km de curva com parada para recarga e almoço. Vence quem chega"
        + " perto do tempo ideal.",
        47, 7, "Largada no Mirante Norte", 60, 18, trip);
    save("Noite dos cupês", "Volta rápida contra o relógio, com a pista iluminada só pelos"
        + " faróis.",
        61, 20, "Autódromo da Serra", 30, 12, trackDay, dragRace);
    save("Salão da conversão", "Oficinas abertas, baterias em corte e palestras sobre trocar o"
        + " motor sem perder a alma do carro.",
        82, 10, "Galpão 9 da Ferroviária", 300, 87, show);
  }

  private void save(String name, String description, int inDays, int hour, String location,
      int capacity, int registrations, Category... types) {
    events.save(new Event(name, description, LocalDate.now().plusDays(inDays).atTime(hour, 0),
        location, capacity, registrations, List.of(types)));
  }
}
