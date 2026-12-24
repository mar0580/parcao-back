package com.parcao.catalogo.infrastructure;

import com.parcao.catalogo.domain.Filial;
import com.parcao.catalogo.domain.Filiais;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class FiliaisJpa implements Filiais {

    private final FilialJpaRepository repository;

    FiliaisJpa(FilialJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Filial> listar() {
        return repository.findAll(Sort.by("nomeLocal")).stream().map(FilialEntity::paraDominio).toList();
    }

    @Override
    public Optional<Filial> buscar(Long id) {
        return repository.findById(id).map(FilialEntity::paraDominio);
    }

    @Override
    public Optional<Filial> buscarPorNome(String texto) {
        return repository.findFirstByNomeLocalIgnoreCase(texto).map(FilialEntity::paraDominio);
    }

    @Override
    public Filial salvar(Filial dominio) {
        FilialEntity entity = dominio.id() == null ? new FilialEntity() : repository.findById(dominio.id()).orElseThrow();
        entity.copiar(dominio);
        return repository.save(entity).paraDominio();
    }

    @Override
    public void excluir(Long id) {
        repository.deleteById(id);
        repository.flush();
    }
}
