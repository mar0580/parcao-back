package com.parcao.model;

import com.parcao.dto.FechamentoCaixaItemDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Embeddable;


@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FechamentoCaixaItem {

    private Long id;
    private int inicio;
    private int entrada;
    private int perda;
    private int quantidadeFinal;

    public FechamentoCaixaItem(FechamentoCaixaItemDTO fechamentoCaixa) {
        this.id = fechamentoCaixa.getId();
        this.inicio = fechamentoCaixa.getInicio();
        this.entrada = fechamentoCaixa.getEntrada();
        this.perda = fechamentoCaixa.getPerda();
        this.quantidadeFinal = fechamentoCaixa.getQuantidadeFinal();
    }
}
