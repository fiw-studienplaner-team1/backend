package htw.team1.studyPlanner.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Zentrale Konfiguration fuer die API-Dokumentation (Swagger UI / springdoc).
 * <p>
 * Endpunkte, Parameter und DTO-Schemas liest springdoc automatisch aus den
 * Controllern aus. Diese Klasse ist nur fuer Angaben noetig, die NICHT im Code
 * stehen: Titel, Beschreibung und Version der API (oben in Swagger UI) sowie
 * spaeter das Login-Verfahren.
 * <p>
 * Swagger UI: http://localhost:8080/api/swagger-ui.html
 */
@Configuration
public class OpenApiConfig
{

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI studyPlannerOpenAPI()
    {
        return new OpenAPI()
                .info(new Info()
                        .title("Studienplaner API")
                        .description("REST-API des Studienplaners. Jeder Endpunkt laesst sich hier ueber \"Try it out\" direkt ausprobieren.")
                        .version("1.0"))
                // Login-Verfahren: JWT im Header "Authorization: Bearer <token>"
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}