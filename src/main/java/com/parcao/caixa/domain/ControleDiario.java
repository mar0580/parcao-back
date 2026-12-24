package com.parcao.caixa.domain;

import com.parcao.shared.domain.Dinheiro;
import com.parcao.shared.domain.NaoEncontradoException;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Confronto entre contagem do caixa e vendas de um produto, com os totais da filial.
 * As fórmulas são as que o sistema já usava.
 */
public record ControleDiario(ResumoProduto produto, List<ResumoProduto> filial, List<String> observacoes) {

    private static final String MATERIA_PRIMA = "cocos";
    private static final List<String> DERIVADOS_DO_COCO = List.of("copo", "garrafa");

    public static ControleDiario de(Long produtoId, List<ResumoProduto> filial, List<String> observacoes) {
        ResumoProduto produto = filial.stream()
                .filter(r -> r.produtoId().equals(produtoId) && r.fechamentos() > 0)
                .findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Nenhum fechamento de caixa deste produto no período"));
        return new ControleDiario(produto, List.copyOf(filial), List.copyOf(observacoes));
    }

    /** Vendido menos o custo do que saiu ou se perdeu. */
    public Dinheiro margemProduto() {
        return produto.vendido().menos(produto.custoComPerda());
    }

    public Dinheiro totalDerivadosDoCoco() {
        return somar(r -> DERIVADOS_DO_COCO.stream().anyMatch(d -> r.descricao().toLowerCase().startsWith(d)), ResumoProduto::vendido);
    }

    public Dinheiro totalBruto() {
        return somar(r -> true, ResumoProduto::totalPelaSaida);
    }

    public Dinheiro totalLiquido() {
        Dinheiro vendido = somar(r -> true, ResumoProduto::vendido);
        Dinheiro custos = somar(r -> true, ResumoProduto::custoDaSaida);
        Dinheiro custoDoCoco = somar(r -> r.descricao().equalsIgnoreCase(MATERIA_PRIMA),
                r -> new Dinheiro(r.custoCadastro()).vezes(r.saida() + r.perda()));
        return vendido.menos(custos).menos(custoDoCoco);
    }

    private Dinheiro somar(Predicate<ResumoProduto> filtro, Function<ResumoProduto, Dinheiro> valor) {
        return filial.stream().filter(filtro).map(valor).reduce(Dinheiro.ZERO, Dinheiro::mais);
    }
}
