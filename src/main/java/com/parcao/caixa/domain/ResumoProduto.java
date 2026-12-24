package com.parcao.caixa.domain;

import com.parcao.shared.domain.Dinheiro;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Contagens do caixa e vendas de um produto, somadas em um período. */
public record ResumoProduto(Long produtoId, String descricao, BigDecimal precoCadastro, BigDecimal custoCadastro,
                            int fechamentos, int inicio, int entrada, int perda, int quantidadeFinal,
                            int quantidadeVendida, BigDecimal valorVendido, BigDecimal custoVendido) {

    private static final int ESCALA_UNITARIA = 6;

    public int saida() {
        return inicio + entrada - perda - quantidadeFinal;
    }

    /** Média praticada no período; sem vendas, vale o cadastro. */
    public BigDecimal precoUnitario() {
        return quantidadeVendida == 0 ? precoCadastro : dividir(valorVendido);
    }

    public BigDecimal custoUnitario() {
        return quantidadeVendida == 0 ? custoCadastro : dividir(custoVendido);
    }

    /** O que deveria ter entrado no caixa pela contagem física. */
    public Dinheiro totalPelaSaida() {
        return vezes(precoUnitario(), saida());
    }

    public Dinheiro custoDaSaida() {
        return vezes(custoUnitario(), saida());
    }

    public Dinheiro custoComPerda() {
        return vezes(custoUnitario(), saida() + perda);
    }

    public Dinheiro vendido() {
        return new Dinheiro(valorVendido);
    }

    private BigDecimal dividir(BigDecimal valor) {
        return valor.divide(BigDecimal.valueOf(quantidadeVendida), ESCALA_UNITARIA, RoundingMode.HALF_UP);
    }

    private static Dinheiro vezes(BigDecimal unitario, int quantidade) {
        return new Dinheiro(unitario.multiply(BigDecimal.valueOf(quantidade)));
    }
}
