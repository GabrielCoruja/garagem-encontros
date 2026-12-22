package com.gabriel.meets.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Pedido de inscrição.
 *
 * @param attendeeName      quem vai
 * @param email             e-mail
 * @param wantsCar          se quer um carro da Locadora
 * @param preferredCategory tipo de carro, ou nulo para qualquer um
 */
public record RegistrationRequestDto(
    @NotBlank(message = "Name must have at least 3 characters")
    @Size(min = 3, max = 255, message = "Name must have at least 3 characters")
    String attendeeName,

    @NotBlank(message = "Email must be valid")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must be valid")
    String email,

    @JsonProperty("needsCar")
    Boolean wantsCar,

    @Pattern(regexp = "^(compact|sedan|coupe|van|round)?$", message = "Unknown car category")
    String preferredCategory
) {

  /**
   * Diz se a pessoa quer um carro. Quem não responde vai por conta própria.
   *
   * @return verdadeiro só se ela pediu
   */
  public boolean needsCar() {
    return Boolean.TRUE.equals(wantsCar);
  }
}
