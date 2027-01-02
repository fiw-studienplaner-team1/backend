package htw.team1.studyPlanner.config;

import htw.team1.studyPlanner.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity  // Aktiviert @PreAuthorize in den Controllern
public class SecurityConfig
{

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter)
    {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // encoder wird gebraucht zum Hashen und Pruefen der Passwoerter (BCrypt), wird spaeter in Registrierung und Login verwendet
    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception
    {
        return http
                // CSRF ist bei einer zustandslosen API mit Token im Header nicht noetig
                .csrf(AbstractHttpConfigurer::disable)
                // nutzt die vorhandene CorsConfig, damit der Angular-Dev-Server (Port 4200) und das Frontend auf dem Server zugreifen duerfen
                .cors(Customizer.withDefaults())
                // keine Server-Session, die Anmeldung steckt allein im Token
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // ohne gueltigen Token 401 statt 403, damit das Frontend die Abmeldung erkennt
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(request -> request
                        // Registrierung, Login, E-Mail-Bestaetigung und das Annehmen einer Einladung sind ohne Token erreichbar
                        .requestMatchers("/auth/login", "/auth/register",
                                "/auth/verify-email", "/auth/resend-verification",
                                "/auth/accept-invitation").permitAll()
                        // Swagger-Dokumentation
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // alles andere nur mit gueltigem Token
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}