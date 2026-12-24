package com.parcao.identidade.web;

import com.parcao.identidade.domain.Perfil;
import com.parcao.identidade.domain.Usuario;

import java.util.Set;

record UsuarioResponse(Long id, String login, String nome, String email, Set<Perfil> perfis, Set<Long> filiais) {

    static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.id(), u.login(), u.nome(), u.email(), u.perfis(), u.filiais());
    }
}
