package com.parcao.catalogo.domain;

import java.util.List;
import java.util.Optional;

public interface Filiais {

    List<Filial> listar();

    Optional<Filial> buscar(Long id);

    Optional<Filial> buscarPorNome(String nome);

    Filial salvar(Filial filial);

    void excluir(Long id);
}
