package digit.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger/OpenAPI configuration for Birth Registration Service.
 * Provides API documentation accessible at /swagger-ui/index.html
 * 
 * @author DIGIT
 * @version 1.0
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI birthRegistrationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Birth Registration Service API")
                        .description("DIGIT-compliant microservice for managing birth registration applications. " +
                                "Provides APIs for creating, searching, and updating birth registration applications " +
                                "with workflow integration.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("DIGIT Support")
                                .url("https://digit.org")
                                .email("support@digit.org"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080/birth-registration")
                                .description("Local Development Server"),
                        new Server()
                                .url("https://dev.digit.org/birth-registration")
                                .description("DIGIT Dev Environment")
                ));
    }
}
