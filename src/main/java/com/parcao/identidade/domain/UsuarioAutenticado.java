package com.parcao.identidade.domain;

import com.parcao.shared.domain.AcessoNegadoException;

import java.util.Set;

/** Quem fez a requisição, conforme o token. */
public record UsuarioAutenticado(Long id, Set<Perfil> perfis, Set<Long> filiais) {

    public static UsuarioAutenticado de(Usuario usuario) {
        return new UsuarioAutenticado(usuario.id(), usuario.perfis(), usuario.filiais());
    }

    public void exigirAcessoFilial(Long filialId) {
        if (!perfis.contains(Perfil.ADMIN) && !filiais.contains(filialId)) {
            throw new AcessoNegadoException("Usuário sem acesso a esta filial");
        }
    }
}
