package com.parcao.catalogo.domain;

import java.util.List;
import java.util.Optional;

public interface FormasPagamento {

    List<FormaPagamento> listar();

    Optional<FormaPagamento> buscar(Long id);

    Optional<FormaPagamento> buscarPorNome(String nome);

    FormaPagamento salvar(FormaPagamento forma);

    void excluir(Long id);
}
