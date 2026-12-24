package com.parcao.identidade.domain;

import java.util.List;
import java.util.Optional;

public interface Usuarios {

    List<Usuario> listar();

    Optional<Usuario> buscar(Long id);

    Optional<Usuario> buscarPorLoginOuEmail(String identificacao);

    Usuario salvar(Usuario usuario);

    void excluir(Long id);
}
