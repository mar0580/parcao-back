package com.parcao.identidade.web;

import com.parcao.identidade.application.Autenticacao;
import com.parcao.identidade.domain.UsuarioAutenticado;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

class FiltroToken extends OncePerRequestFilter {

    private static final String PREFIXO = "Bearer ";

    private final Autenticacao autenticacao;

    FiltroToken(Autenticacao autenticacao) {
        this.autenticacao = autenticacao;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String cabecalho = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (cabecalho != null && cabecalho.startsWith(PREFIXO)) {
            autenticacao.autenticar(cabecalho.substring(PREFIXO.length())).ifPresent(FiltroToken::registrar);
        }
        chain.doFilter(request, response);
    }

    private static void registrar(UsuarioAutenticado usuario) {
        var papeis = usuario.perfis().stream().map(p -> new SimpleGrantedAuthority("ROLE_" + p.name())).toList();
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(new UsernamePasswordAuthenticationToken(usuario, null, papeis));
        SecurityContextHolder.setContext(contexto);
    }
}
