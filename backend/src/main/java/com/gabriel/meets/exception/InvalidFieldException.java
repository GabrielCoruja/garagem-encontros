package com.gabriel.meets.exception;

/**
 * Um campo tem um valor que só dá para conferir olhando o banco. Vira resposta 400, no mesmo
 * formato dos outros erros de preenchimento.
 */
public class InvalidFieldException extends RuntimeException {

  private final String field;

  /**
   * Cria o erro.
   *
   * @param field   nome do campo
   * @param message o que há de errado
   */
  public InvalidFieldException(String field, String message) {
    super(message);
    this.field = field;
  }

  public String getField() {
    return field;
  }
}
