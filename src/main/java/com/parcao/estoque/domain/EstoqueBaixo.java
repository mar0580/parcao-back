package com.parcao.estoque.domain;

/** Uma venda deixou o produto no limite mínimo da filial, ou abaixo dele. */
public record EstoqueBaixo(Long filialId, String produto, int restante) {
}
