package com.parcao.vendas.domain;

import com.parcao.shared.domain.Dinheiro;
import com.parcao.shared.domain.RegraVioladaException;

import static com.parcao.shared.domain.Validacao.naoNegativo;
import static com.parcao.shared.domain.Validacao.texto;

public record Cliente(Long id, String nome, String telefone, Dinheiro saldo) {

    public Cliente {
        nome = texto(nome, "Nome");
        telefone = texto(telefone, "Telefone");
        naoNegativo(saldo, "Saldo");
    }

    public Cliente debitar(Dinheiro valor) {
        if (saldo.menorQue(valor)) {
            throw new RegraVioladaException("Saldo insuficiente de " + nome);
        }
        return new Cliente(id, nome, telefone, saldo.menos(valor));
    }
}
