package com.parcao.estoque.application;

import com.parcao.shared.domain.DadoInvalidoException;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public record ItemSolicitado(Long produtoId, int quantidade) {

    /** Soma repetições e ordena por produto, para que transações simultâneas bloqueiem na mesma ordem. */
    public static List<ItemSolicitado> agrupar(List<ItemSolicitado> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new DadoInvalidoException("Informe ao menos um produto");
        }
        Map<Long, Integer> porProduto = new TreeMap<>();
        itens.forEach(i -> porProduto.merge(i.produtoId(), i.quantidade(), Math::addExact));
        return porProduto.entrySet().stream().map(e -> new ItemSolicitado(e.getKey(), e.getValue())).toList();
    }
}
