package htw.team1.studyPlanner.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer
{

    // Erlaubte Frontend-Adressen, kommagetrennt (app.cors.allowed-origins in application.properties).
    // Lokal: http://localhost:4200, auf dem Server per CORS_ALLOWED_ORIGINS in der .env die Server-Adresse.
    // Auf dem Server noetig, weil Spring hinter Apache die Anfrage an 127.0.0.1:8080
    // sieht und den Origin des Browsers sonst als fremde Seite ablehnt (403).
    private final String[] allowedOrigins;

    public CorsConfig(@Value("${app.cors.allowed-origins}") String[] allowedOrigins)
    {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry)
    {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true); //ist fuer cookies
    }
}