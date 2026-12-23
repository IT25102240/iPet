package edu.it25102240.ipet.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
    title = "iPet API",
    version = "v1",
    description = "Cat and dog predictions, feedback, and aggregate statistics."
))
public class OpenApiConfiguration {
}
