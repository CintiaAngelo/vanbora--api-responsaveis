package com.vanbora.api.config;

import com.vanbora.api.modules.user.repository.UserRepository;
import com.vanbora.api.security.AppUserDetailsService;
import com.vanbora.api.security.jwt.JwtAuthenticationFilter;
import com.vanbora.api.security.jwt.JwtProperties;
import com.vanbora.api.security.jwt.JwtService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Configuração de segurança: stateless + JWT, rotas públicas de auth/documentação,
 * e BCrypt para senhas.
 *
 * <p>{@link JwtAuthenticationFilter} vem de {@code vanbora-shared-core} e, ao
 * contrário da versão antiga do monolito, não é um {@code @Component} — é uma
 * classe simples para ser instanciada explicitamente por cada API consumidora
 * (ver {@link #jwtAuthenticationFilter}). Os beans são injetados como
 * PARÂMETROS DE MÉTODO (não no construtor da própria {@code @Configuration})
 * para evitar uma dependência circular entre o bean produzido nesta classe e a
 * própria instanciação dela.
 */
@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    private static final String[] PUBLIC_ENDPOINTS = {
            "/api/auth/**",
            // Config pública (taxas do app) — sem dados sensíveis.
            "/api/config/**",
            // Imagens de perfil/dependente/chat servidas estaticamente.
            "/uploads/**",
            // Handshake do WebSocket; a autenticação real ocorre no CONNECT do STOMP.
            "/ws/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/actuator/health"
    };

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CorsConfigurationSource corsConfigurationSource) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * {@code vanbora-shared-core}'s {@link JwtAuthenticationFilter} não é
     * component-scanned (é uma classe simples), então cada API precisa declarar
     * o bean explicitamente.
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        return new JwtAuthenticationFilter(jwtService, userRepository);
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            AppUserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
