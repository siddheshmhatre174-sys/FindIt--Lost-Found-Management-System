
package com.tatastrive.findit.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.BadJwtException;
import com.tatastrive.findit.repository.UserRepository;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
public class SecurityConfig {

    // Password encoder
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Authentication manager
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    // JWT decoder
    @Bean
    public JwtDecoder jwtDecoder(JwtService jwtService, UserRepository userRepository) {
        JwtDecoder delegate = NimbusJwtDecoder
                .withSecretKey(jwtService.getSecretKey())
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        // Check account state on every authenticated request so deactivation
        // also invalidates JWTs that were issued before deactivation.
        return token -> {
            var jwt = delegate.decode(token);
            var user = userRepository.findByEmail(jwt.getSubject())
                    .orElseThrow(() -> new BadJwtException("Token account no longer exists."));
            if (!user.isActive()) {
                throw new BadJwtException("This account has been deactivated.");
            }
            return jwt;
        };
    }

    // JWT role converter
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    // Main security configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter)
            throws Exception {

        http

            // Disable CSRF for stateless REST APIs
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // JWT-based stateless authentication
            .sessionManagement(session -> session
                    .sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            // Authorization rules
            .authorizeHttpRequests(auth -> auth

                    // Public authentication APIs and API documentation
                    .requestMatchers("/api/auth/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                    // Admin-only APIs
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")

                    // User-specific claim API
                    // MUST come before the admin GET rules
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/claims/my-claims"
                    ).hasAnyRole("USER", "ADMIN")

                    // Submit claim
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/claims/item/*"
                    ).hasAnyRole("USER", "ADMIN")

                    // Admin-only claim GET APIs
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/claims",
                            "/api/claims/*"
                    ).hasRole("ADMIN")

                    // Admin-only claim approval and rejection
                    .requestMatchers(
                            HttpMethod.PUT,
                            "/api/claims/*/approve",
                            "/api/claims/*/reject"
                    ).hasRole("ADMIN")

                    // Category APIs - Read access
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/categories",
                            "/api/categories/**"
                    ).authenticated()

                    // Category APIs - Create
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/categories",
                            "/api/categories/**"
                    ).hasRole("ADMIN")

                    // Category APIs - Update
                    .requestMatchers(
                            HttpMethod.PUT,
                            "/api/categories/**"
                    ).hasRole("ADMIN")

                    // Category APIs - Delete
                    .requestMatchers(
                            HttpMethod.DELETE,
                            "/api/categories/**"
                    ).hasRole("ADMIN")

                    // All remaining APIs require authentication
                    .anyRequest().authenticated()
            )

            // JWT authentication
            .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwt -> jwt
                            .jwtAuthenticationConverter(
                                    jwtAuthenticationConverter
                            )
                    )
            );

        return http.build();
    }
}
