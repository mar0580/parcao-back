package com.parcao.catalogo.infrastructure;

import com.parcao.catalogo.domain.Produto;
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
@Table(name = "produto")
class ProdutoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String descricaoProduto;
    int quantidade;
    BigDecimal valorUnitario;
    BigDecimal valorCustoUnitario;
    @CreationTimestamp
    LocalDateTime dateCriacao;
    @UpdateTimestamp
    LocalDateTime dateAtualizacao;

    void copiar(Produto produto) {
        descricaoProduto = produto.descricao();
        quantidade = produto.estoque();
        valorUnitario = produto.preco().valor();
        valorCustoUnitario = produto.custo().valor();
    }

    Produto paraDominio() {
        return new Produto(id, descricaoProduto, new Dinheiro(valorUnitario), new Dinheiro(valorCustoUnitario), quantidade);
    }
}
