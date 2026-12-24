package com.parcao.vendas.infrastructure;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

interface ClienteJpaRepository extends JpaRepository<ClienteEntity, Long> {

    List<ClienteEntity> findBySaldoCreditoGreaterThan(BigDecimal valor, Sort ordem);

    Optional<ClienteEntity> findByTelefone(String telefone);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ClienteEntity c where c.id = :id")
    Optional<ClienteEntity> bloquear(Long id);
}
