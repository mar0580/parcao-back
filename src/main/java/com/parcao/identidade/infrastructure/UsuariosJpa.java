package com.parcao.identidade.infrastructure;

import com.parcao.identidade.domain.Usuario;
import com.parcao.identidade.domain.Usuarios;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class UsuariosJpa implements Usuarios {

    private final UsuarioJpaRepository repository;

    UsuariosJpa(UsuarioJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Usuario> listar() {
        return repository.findAll(Sort.by("nomeCompleto")).stream().map(UsuarioEntity::paraDominio).toList();
    }

    @Override
    public Optional<Usuario> buscar(Long id) {
        return repository.findById(id).map(UsuarioEntity::paraDominio);
    }

    @Override
    public Optional<Usuario> buscarPorLoginOuEmail(String identificacao) {
        return repository.buscarPorLoginOuEmail(identificacao.trim()).stream().findFirst().map(UsuarioEntity::paraDominio);
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        UsuarioEntity entity = usuario.id() == null ? new UsuarioEntity() : repository.findById(usuario.id()).orElseThrow();
        entity.copiar(usuario, repository.buscarPapeis(usuario.perfis().stream().map(PapelEntity::nomeDe).toList()));
        return repository.save(entity).paraDominio();
    }

    @Override
    public void excluir(Long id) {
        repository.deleteById(id);
        repository.flush();
    }
}
