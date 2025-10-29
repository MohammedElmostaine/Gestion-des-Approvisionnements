package com.example.spring_boot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuration de sécurité pour Spring Boot
 */
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
// ... existing code ...
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Désactiver CSRF pour les APIs REST, en utilisant une référence de méthode
            .csrf(AbstractHttpConfigurer::disable)

            // Configuration des autorisations
            .authorizeHttpRequests(auth -> auth
                // Endpoints publics
                .requestMatchers(
                    "/api/health",
                    "/api/info",
                    "/api/enums",
                    "/actuator/health",
                    "/actuator/info",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**",
                    "/h2-console/**"
                ).permitAll()

                // APIs de gestion - nécessitent une authentification
                .requestMatchers("/api/fournisseurs/**").authenticated()
                .requestMatchers("/api/commandes/**").authenticated()
                .requestMatchers("/api/produits/**").authenticated()
                .requestMatchers("/api/stock/**").authenticated()

                // Actuator endpoints sensibles - admin seulement
                .requestMatchers("/actuator/**").hasRole("ADMIN")

                // Tout le reste nécessite une authentification
                .anyRequest().authenticated()
            )

            // Configuration de l'authentification HTTP Basic avec la nouvelle syntaxe
            .httpBasic(Customizer.withDefaults())

            // Configuration de la session
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Headers de sécurité avec la nouvelle syntaxe
            .headers(headers ->
                headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin) // Pour H2 Console
            );

        return http.build();
    }

    /**
     * Service de gestion des utilisateurs en mémoire
// ... existing code ...
     */
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder().encode("password"))
                .roles("USER")
                .build();

        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder().encode("admin123"))
                .roles("USER", "ADMIN")
                .build();

        UserDetails api = User.builder()
                .username("api")
                .password(passwordEncoder().encode("api2025"))
                .roles("USER", "API")
                .build();

        return new InMemoryUserDetailsManager(user, admin, api);
    }

    /**
     * Encodeur de mot de passe sécurisé
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
