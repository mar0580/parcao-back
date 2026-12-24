package com.parcao.catalogo.infrastructure;

import com.parcao.catalogo.domain.FormaPagamento;
import com.parcao.catalogo.domain.FormasPagamento;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class FormasPagamentoJpa implements FormasPagamento {

    private final FormaPagamentoJpaRepository repository;

    FormasPagamentoJpa(FormaPagamentoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<FormaPagamento> listar() {
        return repository.findAll(Sort.by("nomeTaxa")).stream().map(FormaPagamentoEntity::paraDominio).toList();
    }

    @Override
    public Optional<FormaPagamento> buscar(Long id) {
        return repository.findById(id).map(FormaPagamentoEntity::paraDominio);
    }

    @Override
    public Optional<FormaPagamento> buscarPorNome(String texto) {
        return repository.findFirstByNomeTaxaIgnoreCase(texto).map(FormaPagamentoEntity::paraDominio);
    }

    @Override
    public FormaPagamento salvar(FormaPagamento dominio) {
        FormaPagamentoEntity entity = dominio.id() == null ? new FormaPagamentoEntity() : repository.findById(dominio.id()).orElseThrow();
        entity.copiar(dominio);
        return repository.save(entity).paraDominio();
    }

    @Override
    public void excluir(Long id) {
        repository.deleteById(id);
        repository.flush();
    }
}
