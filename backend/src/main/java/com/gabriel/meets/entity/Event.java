package com.gabriel.meets.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Encontro. A quantidade de inscritos fica aqui, e quem se inscreve segura esta linha: assim a
 * última vaga nunca vai para duas pessoas.
 */
@Entity
@Table(name = "events")
public class Event {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false, length = 1000)
  private String description;

  @Column(nullable = false)
  private LocalDateTime eventDate;

  @Column(nullable = false)
  private String location;

  @Column(nullable = false)
  private int capacity;

  @Column(nullable = false)
  private int registrations;

  @ManyToMany
  @JoinTable(name = "events_categories", joinColumns = @JoinColumn(name = "event_id"),
      inverseJoinColumns = @JoinColumn(name = "category_id"))
  private List<Category> categories = new ArrayList<>();

  /**
   * Usado pelo JPA.
   */
  protected Event() {
  }

  /**
   * Cria um encontro.
   *
   * @param name          nome
   * @param description   texto do cartaz
   * @param eventDate     dia e hora
   * @param location      lugar
   * @param capacity      vagas
   * @param registrations quantas pessoas já estão inscritas
   * @param categories    tipos
   */
  public Event(String name, String description, LocalDateTime eventDate, String location,
      int capacity, int registrations, List<Category> categories) {
    this.registrations = registrations;
    change(name, description, eventDate, location, capacity, categories);
  }

  /**
   * Troca os dados do cartaz.
   *
   * @param newName        nome
   * @param newDescription texto
   * @param newDate        dia e hora
   * @param newLocation    lugar
   * @param newCapacity    vagas
   * @param newCategories  tipos
   */
  public final void change(String newName, String newDescription, LocalDateTime newDate,
      String newLocation, int newCapacity, List<Category> newCategories) {
    name = newName;
    description = newDescription;
    eventDate = newDate;
    location = newLocation;
    capacity = newCapacity;
    categories = new ArrayList<>(newCategories);
  }

  /**
   * Ocupa uma vaga.
   */
  public void takePlace() {
    registrations++;
  }

  /**
   * Libera uma vaga.
   */
  public void freePlace() {
    registrations--;
  }

  /**
   * Diz se não cabe mais ninguém.
   *
   * @return verdadeiro com todas as vagas ocupadas
   */
  public boolean isFull() {
    return registrations >= capacity;
  }

  /**
   * Dia do encontro, sem a hora.
   *
   * @return o dia
   */
  public LocalDate getDay() {
    return eventDate.toLocalDate();
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public LocalDateTime getEventDate() {
    return eventDate;
  }

  public String getLocation() {
    return location;
  }

  public int getCapacity() {
    return capacity;
  }

  public int getRegistrations() {
    return registrations;
  }

  public List<Category> getCategories() {
    return categories;
  }
}
