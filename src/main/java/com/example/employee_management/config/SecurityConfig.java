package com.example.employee_management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/auth/register", "/login", "/error").permitAll()
                        .requestMatchers("/auth/csrf").authenticated()
                        .requestMatchers(HttpMethod.GET,
                                "/employees", "/employees/list")
                        .hasAnyRole("USER", "ADMIN")
                        .anyRequest().hasRole("ADMIN"))
                .formLogin(form -> form
                        .defaultSuccessUrl("/employees/list", true)
                        .failureHandler((request, response, exception)
                                -> response.sendRedirect(
                                        request.getContextPath() + "/login?error"))
                        .permitAll())
                .httpBasic(Customizer.withDefaults())
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/auth/register"));

        return http.build();
    }
}
