package com.gabriel.meets.controller.advice;

import com.gabriel.meets.controller.dto.ErrorDto;
import com.gabriel.meets.exception.ConflictException;
import com.gabriel.meets.exception.InvalidFieldException;
import com.gabriel.meets.exception.NotFoundException;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Traduz os erros em respostas que a tela entende. O que não está aqui segue para o Spring, que
 * responde 500 sem mostrar detalhes internos.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

  /**
   * O que foi pedido não existe.
   *
   * @param error o erro
   * @return a frase
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ErrorDto notFound(NotFoundException error) {
    return new ErrorDto(error.getMessage());
  }

  /**
   * O número no endereço não é um número.
   *
   * @param error o erro
   * @return a frase
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ErrorDto notNumber(MethodArgumentTypeMismatchException error) {
    return new ErrorDto("Not found");
  }

  /**
   * O pedido não cabe na situação atual.
   *
   * @param error o erro
   * @return a frase
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.CONFLICT)
  public ErrorDto conflict(ConflictException error) {
    return new ErrorDto(error.getMessage());
  }

  /**
   * Um campo não passou em uma regra que depende do banco.
   *
   * @param error o erro
   * @return o problema do campo
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto invalidField(InvalidFieldException error) {
    return ErrorDto.ofFields(Map.of(error.getField(), error.getMessage()));
  }

  /**
   * Campos preenchidos de forma errada.
   *
   * @param error o erro
   * @return o problema de cada campo
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto invalidFields(MethodArgumentNotValidException error) {
    return ErrorDto.ofFields(error.getBindingResult().getFieldErrors().stream()
        .collect(Collectors.toMap(FieldError::getField,
            field -> String.valueOf(field.getDefaultMessage()), (first, second) -> first)));
  }

  /**
   * O corpo do pedido não é um JSON que dê para ler.
   *
   * @param error o erro
   * @return a frase
   */
  @ExceptionHandler
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErrorDto unreadable(HttpMessageNotReadableException error) {
    return new ErrorDto("Request body could not be read");
  }
}
