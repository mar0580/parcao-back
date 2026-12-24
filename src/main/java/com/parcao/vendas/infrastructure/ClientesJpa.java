package com.parcao.vendas.infrastructure;

import com.parcao.vendas.domain.Cliente;
import com.parcao.vendas.domain.Clientes;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
class ClientesJpa implements Clientes {

    private static final Sort POR_NOME = Sort.by("nomeCliente");

    private final ClienteJpaRepository repository;

    ClientesJpa(ClienteJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Cliente> listar(boolean somenteComSaldo) {
        List<ClienteEntity> encontrados = somenteComSaldo
                ? repository.findBySaldoCreditoGreaterThan(BigDecimal.ZERO, POR_NOME)
                : repository.findAll(POR_NOME);
        return encontrados.stream().map(ClienteEntity::paraDominio).toList();
    }

    @Override
    public Optional<Cliente> buscar(Long id) {
        return repository.findById(id).map(ClienteEntity::paraDominio);
    }

    @Override
    public Optional<Cliente> buscarParaAtualizar(Long id) {
        return repository.bloquear(id).map(ClienteEntity::paraDominio);
    }

    @Override
    public Optional<Cliente> buscarPorTelefone(String telefone) {
        return repository.findByTelefone(telefone).map(ClienteEntity::paraDominio);
    }

    @Override
    public Cliente salvar(Cliente cliente) {
        ClienteEntity entity = cliente.id() == null ? new ClienteEntity() : repository.findById(cliente.id()).orElseThrow();
        entity.copiar(cliente);
        return repository.save(entity).paraDominio();
    }

    @Override
    public void excluir(Long id) {
        repository.deleteById(id);
        repository.flush();
    }
}
