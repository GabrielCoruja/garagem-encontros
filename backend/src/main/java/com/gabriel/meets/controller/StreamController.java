package com.gabriel.meets.controller;

import com.gabriel.meets.stream.ChangeStream;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Aviso em tempo real para as telas abertas. Não carrega dados, só diz que algo mudou.
 */
@RestController
public class StreamController {

  private final ChangeStream changes;

  /**
   * Monta o controller.
   *
   * @param changes telas que estão ouvindo
   */
  public StreamController(ChangeStream changes) {
    this.changes = changes;
  }

  /**
   * Abre o canal de avisos.
   *
   * @return o canal (Server-Sent Events)
   */
  @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter open() {
    return changes.open();
  }
}
