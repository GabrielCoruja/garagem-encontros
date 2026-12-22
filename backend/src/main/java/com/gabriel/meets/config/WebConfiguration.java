package com.gabriel.meets.config;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Endereços que podem chamar a API pelo navegador. Não há cookie nem sessão.
 */
@Configuration
public class WebConfiguration implements WebMvcConfigurer {

  private final List<String> origins;

  /**
   * Monta a configuração.
   *
   * @param origins endereços separados por vírgula
   */
  public WebConfiguration(@Value("${garage.web-origins:*}") List<String> origins) {
    this.origins = origins;
  }

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/**")
        .allowedOrigins(origins.toArray(String[]::new))
        .allowedMethods("GET", "POST", "PUT", "DELETE")
        .allowedHeaders("*");
  }
}
