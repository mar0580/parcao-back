package com.parcao.catalogo.domain;

import com.parcao.shared.domain.Dinheiro;
import com.parcao.shared.domain.RegraVioladaException;

import static com.parcao.shared.domain.Validacao.naoNegativo;
import static com.parcao.shared.domain.Validacao.positivo;
import static com.parcao.shared.domain.Validacao.texto;

/** Produto vendido nas filiais. O estoque aqui é o geral, de onde as filiais são abastecidas. */
public record Produto(Long id, String descricao, Dinheiro preco, Dinheiro custo, int estoque) {

    public Produto {
        descricao = texto(descricao, "Descrição");
        naoNegativo(preco, "Preço");
        naoNegativo(custo, "Custo");
        naoNegativo(estoque, "Estoque");
    }

    public static Produto novo(String descricao, Dinheiro preco, Dinheiro custo, int estoque) {
        return new Produto(null, descricao, preco, custo, estoque);
    }

    /** O estoque só muda por entrada ou retirada. */
    public Produto alterar(String descricao, Dinheiro preco, Dinheiro custo) {
        return new Produto(id, descricao, preco, custo, estoque);
    }

    public Produto receber(int quantidade) {
        return new Produto(id, descricao, preco, custo, estoque + positivo(quantidade, "Quantidade"));
    }

    public Produto retirar(int quantidade) {
        if (positivo(quantidade, "Quantidade") > estoque) {
            throw new RegraVioladaException("Estoque geral insuficiente de " + descricao + ": disponível " + estoque);
        }
        return new Produto(id, descricao, preco, custo, estoque - quantidade);
    }
}
