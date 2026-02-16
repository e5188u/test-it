package com.example.testit.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http

                .csrf(csrf -> csrf.disable())

                // API:
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()

                        // READ = USER, MANAGER, ADMIN
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/tasks/**")
                        .hasAnyRole("USER", "MANAGER", "ADMIN")

                        // CREATE = MANAGER, ADMIN
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/tasks/**")
                        .hasAnyRole("MANAGER", "ADMIN")

                        // DELETE = ADMIN seulement
                        .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/tasks/**")
                        .hasRole("ADMIN")

                        // le reste -> authentifié
                        .anyRequest().authenticated()
                )


                // Basic Authentication
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    // mots de passe
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
