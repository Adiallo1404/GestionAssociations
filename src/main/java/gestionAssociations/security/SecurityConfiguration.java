package gestionAssociations.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final AuthenticationProvider authenticationProvider;
    private final JwtAuthenticationFilter jwtAuthFilter;

    @Value("${springdoc.swagger-ui.enabled:false}")
    private boolean swaggerEnabled;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {

                    if (swaggerEnabled) {
                        auth.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll();
                    }

                    auth
                            // ✅ AUTH — public
                            .requestMatchers("/api/auth/**").permitAll()

                            // ✅ CALENDRIER iCal — flux public (Google Calendar n'envoie pas de JWT)
                            .requestMatchers(HttpMethod.GET, "/v1/calendar/feed/**").permitAll()

                            // ✅ CALENDRIER — token et rotation (authentifié)
                            .requestMatchers("/v1/calendar/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            // ✅ ASSOCIATIONS
                            .requestMatchers(HttpMethod.GET, "/v1/associations/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/associations/**")
                            .hasRole("SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/v1/associations/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/associations/**")
                            .hasRole("SUPER_ADMIN")

                            // ✅ UTILISATEURS
                            .requestMatchers(HttpMethod.GET, "/v1/users/me")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/v1/users/me")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.GET, "/v1/users/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/users/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/v1/users/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/users/**")
                            .hasRole("SUPER_ADMIN")

                            // ✅ RÔLES
                            .requestMatchers(HttpMethod.GET, "/v1/roles/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/roles/**")
                            .hasRole("SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/v1/roles/**")
                            .hasRole("SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/roles/**")
                            .hasRole("SUPER_ADMIN")

                            // ✅ USER-ASSOCIATION-ROLES
                            .requestMatchers(HttpMethod.GET, "/v1/user-association-roles/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/user-association-roles/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/v1/user-association-roles/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/user-association-roles/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // ✅ COTISATION CONFIG
                            .requestMatchers(HttpMethod.GET, "/v1/cotisation-configs/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/cotisation-configs/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/v1/cotisation-configs/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/cotisation-configs/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // ✅ COTISATIONS
                            .requestMatchers(HttpMethod.GET, "/v1/cotisations/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/cotisations/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/v1/cotisations/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/cotisations/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // ✅ MEMBRES
                            .requestMatchers(HttpMethod.GET, "/v1/membres/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/membres/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/v1/membres/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/membres/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // ✅ MEMBER HISTORY
                            .requestMatchers(HttpMethod.GET, "/v1/member-history/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/member-history/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/member-history/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // ✅ DOCUMENTS
                            .requestMatchers(HttpMethod.GET, "/v1/documents/download/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.GET, "/v1/documents/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/documents/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/v1/documents/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/documents/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // ✅ EMAILS ENVOYÉS
                            .requestMatchers(HttpMethod.GET, "/v1/emails-envoyes/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/emails-envoyes/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/emails-envoyes/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // ✅ NOTIFICATIONS
                            .requestMatchers(HttpMethod.GET, "/v1/notifications/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/notifications/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/v1/notifications/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/notifications/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // ✅ LIENS DE PARTAGE
                            .requestMatchers(HttpMethod.GET, "/v1/liens-partage/token/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.GET, "/v1/liens-partage/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST, "/v1/liens-partage/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/liens-partage/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // ✅ EMAIL CODES
                            .requestMatchers("/v1/email-codes/**").authenticated()

                            // 🔒 tout le reste — authentifié
                            .anyRequest().authenticated();
                })
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}