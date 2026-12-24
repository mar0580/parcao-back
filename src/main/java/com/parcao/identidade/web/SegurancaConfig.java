package com.parcao.identidade.web;

import com.parcao.identidade.application.Autenticacao;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

@Configuration
class SegurancaConfig {

    private static final String API = "/api/v1";
    private static final String ADMIN = "ADMIN";
    private static final String MODERATOR = "MODERATOR";

    private final JsonMapper json;

    SegurancaConfig(JsonMapper json) {
        this.json = json;
    }

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, Autenticacao autenticacao) {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(r -> r
                        .requestMatchers(HttpMethod.POST, API + "/sessoes").permitAll()
                        .requestMatchers("/actuator/health", "/error").permitAll()
                        .requestMatchers(API + "/usuarios/me/**").authenticated()
                        .requestMatchers(API + "/usuarios/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, API + "/**").authenticated()
                        .requestMatchers(HttpMethod.POST, API + "/produtos/*/entradas").hasAnyRole(ADMIN, MODERATOR)
                        .requestMatchers(HttpMethod.POST, API + "/filiais/*/abastecimentos").hasAnyRole(ADMIN, MODERATOR)
                        .requestMatchers(HttpMethod.POST, API + "/filiais/*/vendas", API + "/filiais/*/fechamentos").authenticated()
                        .requestMatchers(HttpMethod.POST, API + "/clientes").hasAnyRole(ADMIN, MODERATOR)
                        .requestMatchers(HttpMethod.PUT, API + "/clientes/*").hasAnyRole(ADMIN, MODERATOR)
                        .anyRequest().hasRole(ADMIN))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> escrever(res, HttpStatus.UNAUTHORIZED, "Entre novamente para continuar"))
                        .accessDeniedHandler((req, res, ex) -> escrever(res, HttpStatus.FORBIDDEN, "Seu perfil não permite esta operação")))
                .addFilterBefore(new FiltroToken(autenticacao), UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    private void escrever(HttpServletResponse response, HttpStatus status, String mensagem) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json.writeValueAsString(ProblemDetail.forStatusAndDetail(status, mensagem)));
    }
}
