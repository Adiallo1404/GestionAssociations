package gestionAssociations.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

    @Value("${ai.actions.enabled:false}")
    private boolean aiActionsEnabled;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {

                    auth.requestMatchers(
                            "/v3/api-docs/**",
                            "/api-docs/**",
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/webjars/**"
                    ).permitAll();

                    auth
                            // Public endpoints
                            .requestMatchers("/api/auth/**").permitAll()
                            .requestMatchers(HttpMethod.GET, "/v1/calendar/feed/**").permitAll()
                            .requestMatchers(HttpMethod.POST, "/v1/emails-envoyes/contact").permitAll()

                            // Calendar
                            .requestMatchers("/v1/calendar/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            // AI chat and streaming
                            .requestMatchers(
                                    HttpMethod.POST,
                                    "/v1/associations/*/ai/chat",
                                    "/v1/associations/*/ai/chat/stream"
                            )
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            // AI conversations
                            .requestMatchers(HttpMethod.GET, "/v1/associations/*/ai/conversations/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.POST, "/v1/associations/*/ai/conversations")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(
                                    HttpMethod.PATCH,
                                    "/v1/associations/*/ai/conversations/*/title",
                                    "/v1/associations/*/ai/conversations/*/archive",
                                    "/v1/associations/*/ai/conversations/*/restore"
                            )
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            // AI tool executions
                            .requestMatchers(HttpMethod.GET, "/v1/associations/*/ai/tool-executions/*")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            // AI action confirmations
                            .requestMatchers(HttpMethod.GET, "/v1/associations/*/ai/confirmations/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.PATCH, "/v1/associations/*/ai/confirmations/*/cancel")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN");

                    // Enable action decisions only when explicitly configured.
                    if (aiActionsEnabled) {

                        auth.requestMatchers(
                                HttpMethod.POST,
                                "/v1/associations/*/ai/confirmations/*/decision"
                        ).hasAnyRole("USER", "ADMIN", "SUPER_ADMIN");

                    } else {

                        auth.requestMatchers(
                                HttpMethod.POST,
                                "/v1/associations/*/ai/confirmations/*/decision"
                        ).denyAll();
                    }

                    auth
                            // Deny unconfigured AI endpoints
                            .requestMatchers("/v1/associations/*/ai/**").denyAll()

                            // Associations
                            .requestMatchers(HttpMethod.GET, "/v1/associations/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.POST, "/v1/associations/**")
                            .hasRole("SUPER_ADMIN")

                            .requestMatchers(HttpMethod.PUT, "/v1/associations/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.DELETE, "/v1/associations/**")
                            .hasRole("SUPER_ADMIN")

                            // Users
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

                            // Roles
                            .requestMatchers("/v1/roles/**")
                            .hasRole("SUPER_ADMIN")

                            // Contributions
                            .requestMatchers(HttpMethod.GET, "/v1/cotisations/suivi")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.GET, "/v1/cotisations/non-cotisants")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            .requestMatchers("/v1/cotisations/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            // Notifications
                            .requestMatchers("/v1/notifications/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            // Emails
                            .requestMatchers("/v1/emails-envoyes/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            // Members
                            .requestMatchers(HttpMethod.GET, "/v1/members/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.POST, "/v1/members/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.PUT, "/v1/members/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.DELETE, "/v1/members/**")
                            .hasRole("SUPER_ADMIN")

                            // Bureaus
                            .requestMatchers(HttpMethod.GET, "/v1/bureaux/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.POST, "/v1/bureaux/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.PUT, "/v1/bureaux/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.PATCH, "/v1/bureaux/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.DELETE, "/v1/bureaux/**")
                            .hasRole("SUPER_ADMIN")

                            // Projects
                            .requestMatchers(HttpMethod.GET, "/v1/projets/**")
                            .hasAnyRole("USER", "ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.POST, "/v1/projets/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.PUT, "/v1/projets/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            .requestMatchers(HttpMethod.DELETE, "/v1/projets/**")
                            .hasAnyRole("ADMIN", "SUPER_ADMIN")

                            .anyRequest().authenticated();
                })
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                this::extractRealmRoles
        );

        return converter;
    }

    private Collection<GrantedAuthority> extractRealmRoles(Jwt jwt) {

        Map<String, Object> realmAccess =
                jwt.getClaim("realm_access");

        if (realmAccess == null
                || !(realmAccess.get("roles") instanceof List<?> roles)) {

            return List.of();
        }

        return roles.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .map(role -> role.toUpperCase(Locale.ROOT))
                .distinct()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "https://gestion-associations-front.vercel.app",
                "https://pottalai.vercel.app"
        ));

        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "PATCH",
                "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}