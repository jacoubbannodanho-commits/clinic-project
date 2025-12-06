package se.lab.patientservice.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // Viktigt för CORS
                .cors(Customizer.withDefaults())
                // Vi använder JWT, ingen session/CSRF
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Tillåt preflight-requests från browsern
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Health/open endpoints
                        .requestMatchers("/actuator/**").permitAll()

                        // Hämta patienter – alla roller
                        .requestMatchers(HttpMethod.GET, "/api/patients/**")
                        .hasAnyRole("doctor", "staff", "patient")

                        // Skapa/uppdatera/radera – bara doctor/staff
                        .requestMatchers("/api/patients/**")
                        .hasAnyRole("doctor", "staff")

                        // Allt annat kräver auth
                        .anyRequest().authenticated()
                )
                // Säg åt Spring Security att använda JWT från Keycloak
                .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()));

        return http.build();
    }
}
