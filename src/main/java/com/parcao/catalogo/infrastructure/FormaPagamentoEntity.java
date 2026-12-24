package com.parcao.catalogo.infrastructure;

import com.parcao.catalogo.domain.FormaPagamento;
import com.parcao.shared.domain.Dinheiro;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "taxa_venda")
class FormaPagamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String nomeTaxa;
    BigDecimal valorTaxa;
    BigDecimal percentualTaxa;
    boolean usaSaldo;
    @CreationTimestamp
    LocalDateTime dateCriacao;
    @UpdateTimestamp
    LocalDateTime dateAtualizacao;

    void copiar(FormaPagamento forma) {
        nomeTaxa = forma.nome();
        valorTaxa = forma.valorTaxa().valor();
        percentualTaxa = forma.percentualTaxa();
        usaSaldo = forma.usaSaldo();
    }

    FormaPagamento paraDominio() {
        return new FormaPagamento(id, nomeTaxa, new Dinheiro(valorTaxa), percentualTaxa, usaSaldo);
    }
}
