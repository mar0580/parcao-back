package com.parcao.catalogo.infrastructure;

import com.parcao.catalogo.domain.Filial;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "filial")
class FilialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String nomeLocal;
    String descricaoLocal;
    @CreationTimestamp
    LocalDateTime dateCriacao;
    @UpdateTimestamp
    LocalDateTime dateAtualizacao;

    void copiar(Filial filial) {
        nomeLocal = filial.nome();
        descricaoLocal = filial.descricao();
    }

    Filial paraDominio() {
        return new Filial(id, nomeLocal, descricaoLocal);
    }
}
