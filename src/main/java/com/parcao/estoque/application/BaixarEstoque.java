package com.parcao.estoque.application;

import com.parcao.estoque.domain.EstoqueBaixo;
import com.parcao.estoque.domain.EstoqueFilial;
import com.parcao.shared.domain.RegraVioladaException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BaixarEstoque {

    private final EstoqueFilial estoque;
    private final ApplicationEventPublisher eventos;
    private final int minimo;

    public BaixarEstoque(EstoqueFilial estoque, ApplicationEventPublisher eventos,
                         @Value("${parcao.estoque.minimo}") int minimo) {
        this.estoque = estoque;
        this.eventos = eventos;
        this.minimo = minimo;
    }

    @Transactional
    public void executar(Long filialId, Long produtoId, String descricao, int quantidade) {
        int restante = estoque.baixar(filialId, produtoId, quantidade)
                .orElseThrow(() -> new RegraVioladaException("Estoque insuficiente de " + descricao + " na filial"));
        if (restante <= minimo) {
            eventos.publishEvent(new EstoqueBaixo(filialId, descricao, restante));
        }
    }
}
