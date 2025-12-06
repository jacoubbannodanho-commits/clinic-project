package se.lab.encounterservice.security;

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
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Preflight
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Actuator
                        .requestMatchers("/actuator/**").permitAll()

                        // Läs-endpoints – doctor/staff/patient
                        .requestMatchers(HttpMethod.GET, "/api/encounters/**").hasAnyRole("doctor", "staff", "patient")
                        .requestMatchers(HttpMethod.GET, "/api/conditions/**").hasAnyRole("doctor", "staff", "patient")
                        .requestMatchers(HttpMethod.GET, "/api/practitioners/**").hasAnyRole("doctor", "staff", "patient")
                        .requestMatchers(HttpMethod.GET, "/api/encounters/*/observations/**").hasAnyRole("doctor", "staff", "patient")

                        // Skriv-endpoints – bara doctor/staff
                        .requestMatchers("/api/encounters/**").hasAnyRole("doctor", "staff")
                        .requestMatchers("/api/conditions/**").hasAnyRole("doctor", "staff")
                        .requestMatchers("/api/practitioners/**").hasAnyRole("doctor", "staff")
                        .requestMatchers("/api/encounters/*/observations/**").hasAnyRole("doctor", "staff")

                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()));

        return http.build();
    }
}
