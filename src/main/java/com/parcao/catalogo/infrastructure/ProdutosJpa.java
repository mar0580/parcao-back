package com.parcao.catalogo.infrastructure;

import com.parcao.catalogo.domain.Produto;
import com.parcao.catalogo.domain.Produtos;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class ProdutosJpa implements Produtos {

    private final ProdutoJpaRepository repository;

    ProdutosJpa(ProdutoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Produto> listar() {
        return repository.findAll(Sort.by("descricaoProduto")).stream().map(ProdutoEntity::paraDominio).toList();
    }

    @Override
    public Optional<Produto> buscar(Long id) {
        return repository.findById(id).map(ProdutoEntity::paraDominio);
    }

    @Override
    public Optional<Produto> buscarParaAtualizar(Long id) {
        return repository.bloquear(id).map(ProdutoEntity::paraDominio);
    }

    @Override
    public Optional<Produto> buscarPorDescricao(String texto) {
        return repository.findFirstByDescricaoProdutoIgnoreCase(texto).map(ProdutoEntity::paraDominio);
    }

    @Override
    public Produto salvar(Produto dominio) {
        ProdutoEntity entity = dominio.id() == null ? new ProdutoEntity() : repository.findById(dominio.id()).orElseThrow();
        entity.copiar(dominio);
        return repository.save(entity).paraDominio();
    }

    @Override
    public void excluir(Long id) {
        repository.deleteById(id);
        repository.flush();
    }
}
