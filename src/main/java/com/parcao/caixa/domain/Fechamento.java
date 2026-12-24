package com.parcao.caixa.domain;

import com.parcao.shared.domain.DadoInvalidoException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.parcao.shared.domain.Validacao.naoNegativo;

/** Contagem física dos produtos ao fechar o caixa de uma filial. */
public record Fechamento(Long filialId, Long usuarioId, String observacao, List<Contagem> contagens) {

    public Fechamento {
        if (contagens == null || contagens.isEmpty()) {
            throw new DadoInvalidoException("Informe ao menos um produto");
        }
        Set<Long> produtos = new HashSet<>();
        for (Contagem contagem : contagens) {
            if (!produtos.add(contagem.produtoId())) {
                throw new DadoInvalidoException("Produto repetido no fechamento");
            }
        }
        contagens = List.copyOf(contagens);
    }

    public record Contagem(Long produtoId, int inicio, int entrada, int perda, int quantidadeFinal) {

        public Contagem {
            naoNegativo(inicio, "Início");
            naoNegativo(entrada, "Entrada");
            naoNegativo(perda, "Perda");
            naoNegativo(quantidadeFinal, "Quantidade final");
            if (inicio + entrada - perda - quantidadeFinal < 0) {
                throw new DadoInvalidoException("Perda e quantidade final superam o início mais a entrada");
            }
        }
    }
}
