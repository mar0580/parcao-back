package com.parcao.vendas.application;

import com.parcao.shared.domain.NaoEncontradoException;
import com.parcao.shared.domain.RegraVioladaException;
import com.parcao.vendas.domain.Cliente;
import com.parcao.vendas.domain.Clientes;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class CadastroClientes {

    private final Clientes clientes;

    public CadastroClientes(Clientes clientes) {
        this.clientes = clientes;
    }

    @Transactional(readOnly = true)
    public List<Cliente> listar(boolean somenteComSaldo) {
        return clientes.listar(somenteComSaldo);
    }

    public Cliente criar(Cliente novo) {
        exigirTelefoneLivre(novo);
        return clientes.salvar(novo);
    }

    public Cliente alterar(Cliente alterado) {
        clientes.buscarParaAtualizar(alterado.id()).orElseThrow(CadastroClientes::naoEncontrado);
        exigirTelefoneLivre(alterado);
        return clientes.salvar(alterado);
    }

    public void excluir(Long id) {
        clientes.buscar(id).orElseThrow(CadastroClientes::naoEncontrado);
        clientes.excluir(id);
    }

    private void exigirTelefoneLivre(Cliente cliente) {
        clientes.buscarPorTelefone(cliente.telefone())
                .filter(outro -> !Objects.equals(outro.id(), cliente.id()))
                .ifPresent(outro -> {
                    throw new RegraVioladaException("Telefone já cadastrado");
                });
    }

    static NaoEncontradoException naoEncontrado() {
        return new NaoEncontradoException("Cliente não encontrado");
    }
}
