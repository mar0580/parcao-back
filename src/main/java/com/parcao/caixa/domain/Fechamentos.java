package com.parcao.caixa.domain;

import com.parcao.shared.domain.Periodo;

import java.util.List;

public interface Fechamentos {

    Long registrar(Fechamento fechamento);

    /** Um resumo por produto do catálogo, mesmo sem movimento no período. */
    List<ResumoProduto> resumir(Long filialId, Periodo periodo);

    List<String> observacoes(Long filialId, Long produtoId, Periodo periodo);
}
