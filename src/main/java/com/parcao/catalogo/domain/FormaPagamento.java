package com.parcao.catalogo.domain;

import com.parcao.shared.domain.DadoInvalidoException;
import com.parcao.shared.domain.Dinheiro;

import java.math.BigDecimal;

import static com.parcao.shared.domain.Validacao.naoNegativo;
import static com.parcao.shared.domain.Validacao.texto;

public record FormaPagamento(Long id, String nome, Dinheiro valorTaxa, BigDecimal percentualTaxa, boolean usaSaldo) {

    public FormaPagamento {
        nome = texto(nome, "Nome");
        naoNegativo(valorTaxa, "Taxa");
        if (percentualTaxa == null || percentualTaxa.signum() < 0 || percentualTaxa.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new DadoInvalidoException("Percentual da taxa deve estar entre 0 e 100");
        }
    }
}
