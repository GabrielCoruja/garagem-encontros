package com.gabriel.meets.entity;

/**
 * Etapas de uma inscrição.
 */
public enum RegistrationStatus {
  /** Tudo certo: veio sem pedir carro, ou já tem um. */
  CONFIRMED,
  /** Pediu carro e espera a Locadora. */
  WAITING_CAR,
  /** Não havia carro livre. A vaga no encontro continua. */
  WITHOUT_CAR,
  /** Desistiu, ou o encontro foi cancelado. */
  CANCELLED
}
