package com.parcao.vendas.infrastructure;

import com.parcao.shared.domain.Dinheiro;
import com.parcao.vendas.domain.Cliente;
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
@Table(name = "cliente")
class ClienteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String nomeCliente;
    String telefone;
    BigDecimal saldoCredito;
    @CreationTimestamp
    LocalDateTime dateCriacao;
    @UpdateTimestamp
    LocalDateTime dateAtualizacao;

    void copiar(Cliente cliente) {
        nomeCliente = cliente.nome();
        telefone = cliente.telefone();
        saldoCredito = cliente.saldo().valor();
    }

    Cliente paraDominio() {
        return new Cliente(id, nomeCliente, telefone, new Dinheiro(saldoCredito));
    }
}
