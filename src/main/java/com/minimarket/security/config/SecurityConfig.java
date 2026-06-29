package com.minimarket.security.config;

import com.minimarket.security.filter.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private static final String CLIENTE = "CLIENTE";
    private static final String CAJERO = "CAJERO";
    private static final String ADMINISTRADOR = "ADMINISTRADOR";

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Deshabilita CSRF con la nueva sintaxis
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/public/**").permitAll() // Permitir acceso público
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/**")
                        .hasAnyRole(CLIENTE, CAJERO, ADMINISTRADOR)
                        .requestMatchers(HttpMethod.POST, "/api/productos").hasRole(ADMINISTRADOR)
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole(ADMINISTRADOR)
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasRole(ADMINISTRADOR)
                        .requestMatchers("/api/inventario", "/api/inventario/**")
                        .hasAnyRole(ADMINISTRADOR, CAJERO)
                        .requestMatchers(HttpMethod.POST, "/api/ventas").hasRole(CAJERO)
                        .requestMatchers(HttpMethod.GET, "/api/ventas", "/api/ventas/**")
                        .hasAnyRole(CAJERO, ADMINISTRADOR)
                        .requestMatchers("/api/usuarios", "/api/usuarios/**").hasRole(ADMINISTRADOR)
                        .anyRequest().authenticated() // Requiere autenticación para el resto
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                )
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Configuración de encriptación de contraseñas
    }
}
