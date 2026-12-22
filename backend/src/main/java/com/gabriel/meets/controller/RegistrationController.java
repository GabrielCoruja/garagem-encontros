package com.gabriel.meets.controller;

import com.gabriel.meets.controller.dto.RegistrationDto;
import com.gabriel.meets.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ingressos. O número é sorteado, então só quem se inscreveu conhece o endereço.
 */
@RestController
@RequestMapping("/registrations")
public class RegistrationController {

  private final RegistrationService registrations;

  /**
   * Monta o controller.
   *
   * @param registrations serviço de inscrições
   */
  public RegistrationController(RegistrationService registrations) {
    this.registrations = registrations;
  }

  /**
   * Acompanha uma inscrição.
   *
   * @param id número
   * @return a inscrição
   */
  @GetMapping("/{id}")
  @Transactional(readOnly = true)
  public RegistrationDto find(@PathVariable String id) {
    return RegistrationDto.fromEntity(registrations.find(id));
  }

  /**
   * Desiste de uma inscrição.
   *
   * @param id número
   */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void leave(@PathVariable String id) {
    registrations.leave(id);
  }
}
