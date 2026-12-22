package com.gabriel.meets.stream;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Telas que esperam um aviso de mudança.
 */
@Component
public class ChangeStream {

  private static final long HEARTBEAT_MS = 25_000;

  private final List<SseEmitter> screens = new CopyOnWriteArrayList<>();

  /**
   * Registra uma tela.
   *
   * @return o canal dela
   */
  public SseEmitter open() {
    SseEmitter screen = new SseEmitter(0L);
    screen.onCompletion(() -> screens.remove(screen));
    screen.onError(error -> screens.remove(screen));
    screens.add(screen);
    send(screen, SseEmitter.event().comment("ok"));
    return screen;
  }

  /**
   * Marca que algo mudou. As telas só são avisadas depois que a transação for confirmada, para
   * não buscarem dados que ainda não existem.
   */
  public void changed() {
    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
      @Override
      public void afterCommit() {
        screens.forEach(screen -> send(screen, SseEmitter.event().data("changed")));
      }
    });
  }

  /**
   * Mantém os canais vivos e descobre os que já fecharam.
   */
  @Scheduled(fixedDelay = HEARTBEAT_MS)
  public void heartbeat() {
    screens.forEach(screen -> send(screen, SseEmitter.event().comment("ping")));
  }

  private void send(SseEmitter screen, SseEmitter.SseEventBuilder event) {
    try {
      screen.send(event);
    } catch (IOException | IllegalStateException closed) {
      screens.remove(screen);
    }
  }
}
