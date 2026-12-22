package com.mich.ged.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.mich.ged.security.JwtAuthenticationFilter;
import com.mich.ged.security.NonVisiteurAuthorizationManager;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final NonVisiteurAuthorizationManager nonVisiteurAuthorizationManager;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter,
                          NonVisiteurAuthorizationManager nonVisiteurAuthorizationManager) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.nonVisiteurAuthorizationManager = nonVisiteurAuthorizationManager;
    }

    // Chemins des services, dupliqués avec et sans le context-path (/api/v1)
    private static final String[] SERVICES = {"/services", "/services/**", "/api/v1/services", "/api/v1/services/**"};

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Activer CORS avec la configuration définie plus bas
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Profil courant : authentifie mais accessible aussi aux VISIT
                .requestMatchers("/api/v1/auth/me", "/auth/me").authenticated()
                .requestMatchers(
                    "/api/v1/auth/**", 
                    "/auth/**", 
                    "/swagger-ui/**", 
                    "/api-docs/**", 
                    "/v3/api-docs/**", 
                    "/error/**",
                    "/api/v1/error/**",
                    "/actuator/**",
                    "/api/v1/actuator/**"
                ).permitAll()
                // 2. Lecture de la liste des services : publique
                .requestMatchers(HttpMethod.GET, SERVICES).permitAll()
                // 3. Ecriture des services : reservee a l'administrateur
                .requestMatchers(HttpMethod.POST, SERVICES).hasRole("ADMINISTRATEUR")
                .requestMatchers(HttpMethod.PUT, SERVICES).hasRole("ADMINISTRATEUR")
                .requestMatchers(HttpMethod.DELETE, SERVICES).hasRole("ADMINISTRATEUR")
                // 4. Courriers : authentifie (VISIT inclus, avec perimetre restreint via @PreAuthorize/services)
                //    Notifications : reservees aux non-VISIT
                .requestMatchers("/courriers/**", "/api/v1/courriers/**").authenticated()
                .requestMatchers("/documents/**", "/api/v1/documents/**").authenticated()
                .requestMatchers("/notifications/**", "/api/v1/notifications/**").access(nonVisiteurAuthorizationManager)
                // 5. Tout le reste : authentifie et non-VISIT
                .anyRequest().access(nonVisiteurAuthorizationManager)
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 2. Définition du Bean CorsConfigurationSource
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Autoriser l'origine de votre frontend Next.js (ajoutez d'autres ports si nécessaire)
        configuration.setAllowedOrigins(List.of(
            "http://localhost:3000", "http://localhost:3001", "http://localhost:3333", 
            "http://ged.mink67.com", "https://apiged.mink67.com", "https://ged.mink67.com"
        ));
        
        // Autoriser toutes les méthodes HTTP courantes
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        
        // Autoriser les en-têtes envoyés par le client (Authorization, Content-Type, etc.)
        configuration.setAllowedHeaders(List.of("*"));
        
        // Exposer l'en-tête Authorization au frontend si besoin
        configuration.setExposedHeaders(List.of("Authorization", "Content-Disposition"));
        
        // Autoriser l'envoi de cookies/tokens dans la requête
        configuration.setAllowCredentials(true);
        
        // Temps de cache de la réponse Preflight par le navigateur (1 heure)
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Appliquer cette configuration à tous les endpoints (/**)
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}