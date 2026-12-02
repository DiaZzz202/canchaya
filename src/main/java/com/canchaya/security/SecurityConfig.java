package com.canchaya.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.canchaya.service.BitacoraService;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filtro(HttpSecurity http, BitacoraService bitacora) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/", "/login", "/registro", "/error", "/css/**").permitAll()
                .requestMatchers("/canchas/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/disponibilidad")
                    .hasAnyRole("ADMINISTRADOR", "RECEPCIONISTA", "CLIENTE", "MANTENIMIENTO")
                .requestMatchers("/reservas/**")
                    .hasAnyRole("ADMINISTRADOR", "RECEPCIONISTA", "CLIENTE")
                .requestMatchers("/mantenimiento/**").hasRole("MANTENIMIENTO")
                .requestMatchers("/bitacora").hasAnyRole("ADMINISTRADOR", "AUDITOR")
                .anyRequest().authenticated())
            .formLogin(f -> f
                .loginPage("/login")
                .defaultSuccessUrl("/inicio", true)
                .permitAll())
            .logout(l -> l
                .logoutSuccessUrl("/")
                .permitAll())
            .exceptionHandling(e -> e.accessDeniedHandler((req, res, ex) -> {
                Authentication a = SecurityContextHolder.getContext().getAuthentication();
                bitacora.registrar(a != null ? a.getName() : null, "Acceso denegado",
                        req.getMethod() + " " + req.getRequestURI(), "RECHAZADO");
                res.sendError(403);
            }));
        return http.build();
    }
}