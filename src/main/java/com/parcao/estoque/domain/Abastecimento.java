package com.parcao.estoque.domain;

import com.parcao.shared.domain.DadoInvalidoException;

import java.util.List;

import static com.parcao.shared.domain.Validacao.positivo;

/** Transferência de produtos do estoque geral para uma filial. */
public record Abastecimento(Long id, Long filialId, Long usuarioId, List<Item> itens) {

    public Abastecimento {
        if (itens == null || itens.isEmpty()) {
            throw new DadoInvalidoException("Informe ao menos um produto");
        }
        itens = List.copyOf(itens);
    }

    public record Item(Long produtoId, String descricao, int quantidade) {
        public Item {
            positivo(quantidade, "Quantidade");
        }
    }
}
