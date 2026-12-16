package htw.team1.studyPlanner.security;

import htw.team1.studyPlanner.user.entity.User;
import htw.team1.studyPlanner.user.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

// Prueft bei jedem Request den Token im Header "Authorization: Bearer <token>".
// Ist er gueltig und der Account nicht archiviert, gilt der Request/User als angemeldet.
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            if (jwtUtil.validateToken(token)) {
                Long userId = jwtUtil.extractUserId(token);
                Optional<User> user = userRepository.findById(userId);

                // Archivierte oder geloeschte Accounts duerfen nicht mehr zugreifen (Soft-Delete)
                if (user.isPresent() && user.get().getArchivedAt() == null) {
                    // Rollen an Spring Security uebergeben. Der Prefix ROLE_ wird von hasRole(...) erwartet.
                    List<SimpleGrantedAuthority> authorities = user.get().getRoles().stream()
                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                            .toList();

                    // Principal ist die User-ID, im Controller per @AuthenticationPrincipal Long userId abrufbar
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userId, null, authorities);
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    logger.warn("Token gehoert zu einem unbekannten oder archivierten User: {}", userId);
                }
            }
        }

        // WICHTIG: Request an die naechste Komponente weitergeben, sonst endet er hier
        filterChain.doFilter(request, response);
    }
}