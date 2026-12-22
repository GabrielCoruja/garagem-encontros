package com.gabriel.meets.messaging;

/**
 * Guarda o id da conversa enquanto uma mensagem é tratada. As respostas publicadas no caminho
 * levam o mesmo id, e dá para seguir a história inteira no painel da central.
 */
final class Conversation {

  private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

  private Conversation() {
  }

  static String idOr(String otherwise) {
    String current = CURRENT.get();
    return current == null ? otherwise : current;
  }

  static void during(String id, Runnable work) {
    CURRENT.set(id);
    try {
      work.run();
    } finally {
      CURRENT.remove();
    }
  }
}
