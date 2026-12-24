package com.parcao.estoque.domain;

import java.util.List;
import java.util.OptionalInt;

public interface EstoqueFilial {

    List<Posicao> listar(Long filialId);

    void adicionar(Long filialId, Long produtoId, int quantidade);

    /** Baixa atômica. Devolve o que restou, ou vazio se não havia o suficiente. */
    OptionalInt baixar(Long filialId, Long produtoId, int quantidade);

    record Posicao(Long produtoId, String descricao, int quantidade) {
    }
}
