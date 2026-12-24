package com.parcao.catalogo.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface FilialJpaRepository extends JpaRepository<FilialEntity, Long> {

    Optional<FilialEntity> findFirstByNomeLocalIgnoreCase(String nome);
}
