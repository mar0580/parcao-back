package com.parcao.identidade.domain;

import com.parcao.shared.domain.DadoInvalidoException;

import java.util.Set;

import static com.parcao.shared.domain.Validacao.texto;

public record Usuario(Long id, String login, String nome, String email, String senhaCodificada,
                      Set<Perfil> perfis, Set<Long> filiais) {

    public Usuario {
        login = texto(login, "Login");
        nome = texto(nome, "Nome");
        email = texto(email, "E-mail");
        texto(senhaCodificada, "Senha");
        if (perfis == null || perfis.isEmpty()) {
            throw new DadoInvalidoException("Informe ao menos um perfil");
        }
        perfis = Set.copyOf(perfis);
        filiais = filiais == null ? Set.of() : Set.copyOf(filiais);
    }

    public Usuario alterar(String nome, String email, Set<Perfil> perfis, Set<Long> filiais) {
        return new Usuario(id, login, nome, email, senhaCodificada, perfis, filiais);
    }

    public Usuario comSenha(String novaSenhaCodificada) {
        return new Usuario(id, login, nome, email, novaSenhaCodificada, perfis, filiais);
    }
}
