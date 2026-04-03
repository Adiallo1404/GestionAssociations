package gestionAssociations.configurations;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Configuration Swagger - API GestionAssociations
@Configuration
public class SwaggerConfiguration {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Gestion Associations API")
                        .description("API REST pour la gestion des associations.")
                        .version("1.0.0"));
    }
}
