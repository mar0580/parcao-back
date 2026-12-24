package com.parcao.catalogo.infrastructure;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

interface ProdutoJpaRepository extends JpaRepository<ProdutoEntity, Long> {

    Optional<ProdutoEntity> findFirstByDescricaoProdutoIgnoreCase(String descricao);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from ProdutoEntity p where p.id = :id")
    Optional<ProdutoEntity> bloquear(Long id);
}
