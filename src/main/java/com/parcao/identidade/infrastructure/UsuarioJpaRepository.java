package com.parcao.identidade.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Set;

interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, Long> {

    @Query("select u from UsuarioEntity u where lower(u.userName) = lower(:texto) or lower(u.email) = lower(:texto) order by u.id")
    List<UsuarioEntity> buscarPorLoginOuEmail(String texto);

    @Query("select p from PapelEntity p where p.name in :nomes")
    Set<PapelEntity> buscarPapeis(Collection<String> nomes);
}
