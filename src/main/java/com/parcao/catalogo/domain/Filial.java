package com.parcao.catalogo.domain;

import static com.parcao.shared.domain.Validacao.texto;

public record Filial(Long id, String nome, String descricao) {

    public Filial {
        nome = texto(nome, "Nome");
        descricao = texto(descricao, "Descrição");
    }
}
