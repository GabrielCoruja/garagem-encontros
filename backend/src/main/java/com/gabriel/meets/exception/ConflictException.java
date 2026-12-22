package com.gabriel.meets.exception;

/**
 * O pedido faz sentido, mas não cabe na situação atual. Vira resposta 409.
 */
public class ConflictException extends RuntimeException {

  /**
   * Cria o erro.
   *
   * @param message frase para quem usa a tela
   */
  public ConflictException(String message) {
    super(message);
  }
}
