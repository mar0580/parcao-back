package com.parcao.relatorios.application;

import com.parcao.shared.domain.Periodo;

import java.math.BigDecimal;
import java.util.List;

public interface Relatorios {

    List<VendaPorPagamento> vendasPorPagamento(Long filialId, Periodo periodo);

    /** Chaves no formato 2026-12-24 ou 2026-12, conforme o agrupamento. */
    List<Total> vendas(Long filialId, Periodo periodo, AgrupamentoTempo por);

    List<Quantidade> perdasPorMes(Long filialId, Periodo periodo);

    List<Quantidade> perdasPorProduto(Long filialId, Periodo periodo);

    enum AgrupamentoTempo {
        DIA, MES
    }

    enum AgrupamentoPerda {
        MES, PRODUTO
    }

    record VendaPorPagamento(String formaPagamento, int quantidade, BigDecimal total) {
    }

    record Total(String chave, BigDecimal total) {
    }

    record Quantidade(String chave, int quantidade) {
    }
}
