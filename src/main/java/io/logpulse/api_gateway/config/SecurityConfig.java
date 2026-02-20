package io.logpulse.api_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(Customizer.withDefaults())
            .authorizeExchange(exchange -> exchange
                    // ⭐ Allow entire SPA + static pages
                    .pathMatchers(
                            "/",
                            "/*.html",
                            "/*.css",
                            "/*.js",
                            "/*.png",
                            "/*.jpg",
                            "/*.svg",
                            "/*.ico",
                            "/assets/**"
                    ).permitAll()

                    // ⭐ Allow actuator
                    .pathMatchers("/actuator/**").permitAll()

                    // ⭐ Secure ONLY backend APIs
                    .pathMatchers("/api/**").authenticated()

                    // ⭐ Everything else → allow (important for SPA deep links)
                    .anyExchange().permitAll()  // everything else needs auth
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults())); // enable JWT validation

        return http.build();
    }

    /**
     * ✅ Global CORS configuration for WebFlux
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:8081",     // frontend dev URL
                "https://www.logpulse.dev",   // production domain (optional)
                "https://logpulse.dev"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);  // allow cookies / credentials if needed
        config.setMaxAge(3600L); // cache preflight response for 1 hour

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
