package com.parcao.catalogo.domain;

import java.util.List;
import java.util.Optional;

public interface Produtos {

    List<Produto> listar();

    Optional<Produto> buscar(Long id);

    /** Bloqueia o registro até o fim da transação. */
    Optional<Produto> buscarParaAtualizar(Long id);

    Optional<Produto> buscarPorDescricao(String descricao);

    Produto salvar(Produto produto);

    void excluir(Long id);
}
