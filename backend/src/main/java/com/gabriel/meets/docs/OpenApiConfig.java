package com.gabriel.meets.docs;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Configuration;

/**
 * Documentação da API, em /swagger-ui.html.
 */
@Configuration
public class OpenApiConfig implements OpenApiCustomizer {

  @Override
  public void customise(OpenAPI openApi) {
    openApi.info(new Info()
        .title("Garagem Encontros")
        .description("Encontros de carros e inscrições da Garagem Coruja. Quem se inscreve pode"
            + " pedir um carro: o pedido vai para a Locadora pelo RabbitMQ, e a resposta muda a"
            + " inscrição quando chegar.")
        .version("2.0.0"));
  }
}
