package com.gabriel.meets.exception;

/**
 * O que foi pedido não existe. Vira resposta 404.
 */
public class NotFoundException extends RuntimeException {

  /**
   * Cria o erro.
   *
   * @param message frase para quem usa a tela
   */
  public NotFoundException(String message) {
    super(message);
  }
}
