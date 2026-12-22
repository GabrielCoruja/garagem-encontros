package com.gabriel.meets.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Tipo de encontro, como track day ou passeio.
 */
@Entity
@Table(name = "categories")
public class Category {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 60)
  private String name;

  /**
   * Usado pelo JPA.
   */
  protected Category() {
  }

  /**
   * Cria um tipo.
   *
   * @param name nome
   */
  public Category(String name) {
    this.name = name;
  }

  /**
   * Troca o nome.
   *
   * @param newName novo nome
   */
  public void rename(String newName) {
    name = newName;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }
}
