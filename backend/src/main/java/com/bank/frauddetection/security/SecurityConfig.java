package com.bank.frauddetection.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http)
            throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        // Container ERROR dispatches land here; without this they are
                        // re-evaluated as anonymous and mask the real status code.
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(
                                "/api/admin/**")
                        .hasRole("ADMIN")
                        // Self-service admin access: any authenticated user may check
                        // status or request. The role itself is decided server-side.
                        .requestMatchers(
                                "/api/admin-access/**")
                        .authenticated()
                        .requestMatchers(
                                "/api/customer/**")
                        .hasAnyRole(
                                "CUSTOMER",
                                "ADMIN")
                        .anyRequest()
                        .authenticated()
                )
                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                .build();
    }
}
