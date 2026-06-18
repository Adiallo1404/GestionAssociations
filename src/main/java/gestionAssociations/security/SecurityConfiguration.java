package gestionAssociations.security;

import lombok.RequiredArgsConstructor;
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

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {

                    // Swagger documentation
                    auth.requestMatchers(
                            "/v3/api-docs/**",
                            "/api-docs/**",
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/webjars/**"
                    ).permitAll();

                    auth
                            // Public authentication endpoints
                            .requestMatchers("/api/auth/**").permitAll()

                            // Public calendar feed
                            .requestMatchers(HttpMethod.GET, "/v1/calendar/feed/**").permitAll()

                            // Public contact form
                            .requestMatchers(HttpMethod.POST, "/v1/emails-envoyes/contact").permitAll()

                            // Calendar
                            .requestMatchers("/v1/calendar/**").hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            // Associations
                            .requestMatchers(HttpMethod.GET,    "/v1/associations/**").hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST,   "/v1/associations/**").hasRole("SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT,    "/v1/associations/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/associations/**").hasRole("SUPER_ADMIN")

                            // Users
                            .requestMatchers(HttpMethod.GET,    "/v1/users/me").hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.GET,    "/v1/users/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/users/**").hasRole("SUPER_ADMIN")

                            // Roles
                            .requestMatchers("/v1/roles/**").hasRole("SUPER_ADMIN")

                            // Contributions — specific rules placed BEFORE the general rule
                            .requestMatchers(HttpMethod.GET, "/v1/cotisations/suivi").hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.GET, "/v1/cotisations/non-cotisants").hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers("/v1/cotisations/**").hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            // Notifications
                            .requestMatchers("/v1/notifications/**").hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            // Emails
                            .requestMatchers("/v1/emails-envoyes/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // Members
                            .requestMatchers(HttpMethod.GET,    "/v1/members/**").hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST,   "/v1/members/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT,    "/v1/members/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/members/**").hasRole("SUPER_ADMIN")

                            // Bureaus
                            .requestMatchers(HttpMethod.GET,    "/v1/bureaux/**").hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST,   "/v1/bureaux/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT,    "/v1/bureaux/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PATCH,  "/v1/bureaux/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/bureaux/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // Projects
                            .requestMatchers(HttpMethod.GET,    "/v1/projets/**").hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.POST,   "/v1/projets/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.PUT,    "/v1/projets/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/v1/projets/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                            .anyRequest().authenticated();
                })
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "https://gestion-associations-front.vercel.app"
        ));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}