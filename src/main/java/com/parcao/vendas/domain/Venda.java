package com.parcao.vendas.domain;

import com.parcao.shared.domain.DadoInvalidoException;
import com.parcao.shared.domain.Dinheiro;

import java.util.List;
import java.util.function.Function;

import static com.parcao.shared.domain.Validacao.positivo;

/** Preço e custo são os do produto no momento da venda. */
public record Venda(Long filialId, Long usuarioId, Long clienteId, Long formaPagamentoId, List<Item> itens) {

    public Venda {
        if (itens == null || itens.isEmpty()) {
            throw new DadoInvalidoException("Informe ao menos um produto");
        }
        itens = List.copyOf(itens);
    }

    public Dinheiro total() {
        return somar(Item::total);
    }

    public Dinheiro custo() {
        return somar(Item::custoTotal);
    }

    private Dinheiro somar(Function<Item, Dinheiro> valor) {
        return itens.stream().map(valor).reduce(Dinheiro.ZERO, Dinheiro::mais);
    }

    public record Item(Long produtoId, String descricao, int quantidade, Dinheiro preco, Dinheiro custoUnitario) {

        public Item {
            positivo(quantidade, "Quantidade");
        }

        public Dinheiro total() {
            return preco.vezes(quantidade);
        }

        public Dinheiro custoTotal() {
            return custoUnitario.vezes(quantidade);
        }
    }
}
