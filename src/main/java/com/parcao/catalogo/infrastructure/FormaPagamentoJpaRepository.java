package com.parcao.catalogo.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface FormaPagamentoJpaRepository extends JpaRepository<FormaPagamentoEntity, Long> {

    Optional<FormaPagamentoEntity> findFirstByNomeTaxaIgnoreCase(String nome);
}
