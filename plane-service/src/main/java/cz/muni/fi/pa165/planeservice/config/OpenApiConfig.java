package cz.muni.fi.pa165.planeservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI planeServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Plane Service API")
                        .description("API for managing planes and plane models")
                        .version("1.0"));
    }
}
