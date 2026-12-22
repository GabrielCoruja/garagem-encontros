package com.gabriel.meets.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dados para criar ou renomear um tipo.
 *
 * @param name nome
 */
public record CategoryRequestDto(
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 60, message = "Name must have from 3 to 60 characters")
    String name
) {

}
