package htw.team1.studyPlanner.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer
{

    @Override
    public void addCorsMappings(CorsRegistry registry)
    {
        registry.addMapping("/**")
                // localhost:4200 = Angular-Dev-Server, planit-fiw = Frontend auf dem Server.
                // Auf dem Server noetig, weil Spring hinter Apache die Anfrage an 127.0.0.1:8080
                // sieht und den Origin des Browsers sonst als fremde Seite ablehnt (403).
                .allowedOrigins("http://localhost:4200", "https://planit-fiw.f4.htw-berlin.de")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true); //ist fuer cookies
    }
}