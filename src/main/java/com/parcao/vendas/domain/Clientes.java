package com.parcao.vendas.domain;

import java.util.List;
import java.util.Optional;

public interface Clientes {

    List<Cliente> listar(boolean somenteComSaldo);

    Optional<Cliente> buscar(Long id);

    /** Bloqueia o registro até o fim da transação. */
    Optional<Cliente> buscarParaAtualizar(Long id);

    Optional<Cliente> buscarPorTelefone(String telefone);

    Cliente salvar(Cliente cliente);

    void excluir(Long id);
}
