package com.gabriel.meets;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Encontros da Garagem Coruja: agenda, vagas e inscrições, com carro da Locadora para quem pedir.
 */
@EnableScheduling
@SpringBootApplication
public class MeetsApplication {

  /**
   * Ponto de partida da aplicação.
   *
   * @param args argumentos da linha de comando
   */
  public static void main(String[] args) {
    SpringApplication.run(MeetsApplication.class, args);
  }
}
