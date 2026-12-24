package com.parcao.identidade.application;

import com.parcao.catalogo.application.CadastroFiliais;
import com.parcao.identidade.domain.CodificadorSenha;
import com.parcao.identidade.domain.Perfil;
import com.parcao.identidade.domain.Usuario;
import com.parcao.identidade.domain.Usuarios;
import com.parcao.shared.domain.DadoInvalidoException;
import com.parcao.shared.domain.NaoEncontradoException;
import com.parcao.shared.domain.RegraVioladaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@Transactional
public class CadastroUsuarios {

    private static final int TAMANHO_MINIMO_SENHA = 6;

    private final Usuarios usuarios;
    private final CadastroFiliais filiais;
    private final CodificadorSenha codificador;

    public CadastroUsuarios(Usuarios usuarios, CadastroFiliais filiais, CodificadorSenha codificador) {
        this.usuarios = usuarios;
        this.filiais = filiais;
        this.codificador = codificador;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarios.listar();
    }

    public Usuario criar(String login, String nome, String email, String senha, Set<Perfil> perfis, Set<Long> idsFiliais) {
        Usuario novo = new Usuario(null, login, nome, email, codificar(senha), perfis, idsFiliais);
        return validarESalvar(novo);
    }

    /** Um banco novo não tem quem cadastre os demais. Com qualquer usuário já cadastrado, não faz nada. */
    public boolean criarPrimeiroAdministrador(String login, String email, String senha) {
        if (!usuarios.listar().isEmpty()) {
            return false;
        }
        criar(login, "Administrador", email, senha, Set.of(Perfil.ADMIN), Set.of());
        return true;
    }

    public Usuario alterar(Long id, String nome, String email, Set<Perfil> perfis, Set<Long> idsFiliais, Long solicitanteId) {
        Usuario alterado = buscar(id).alterar(nome, email, perfis, idsFiliais);
        if (id.equals(solicitanteId) && !alterado.perfis().contains(Perfil.ADMIN)) {
            throw new RegraVioladaException("Você não pode remover o próprio perfil de administrador");
        }
        return validarESalvar(alterado);
    }

    public void trocarSenha(Long id, String senhaAtual, String novaSenha) {
        Usuario usuario = buscar(id);
        if (!codificador.confere(senhaAtual, usuario.senhaCodificada())) {
            throw new RegraVioladaException("Senha atual incorreta");
        }
        usuarios.salvar(usuario.comSenha(codificar(novaSenha)));
    }

    public void excluir(Long id, Long solicitanteId) {
        if (id.equals(solicitanteId)) {
            throw new RegraVioladaException("Você não pode excluir o próprio usuário");
        }
        buscar(id);
        usuarios.excluir(id);
    }

    private Usuario buscar(Long id) {
        return usuarios.buscar(id).orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado"));
    }

    private Usuario validarESalvar(Usuario usuario) {
        usuario.filiais().forEach(filiais::buscar);
        exigirLivre(usuario.login(), usuario);
        exigirLivre(usuario.email(), usuario);
        return usuarios.salvar(usuario);
    }

    private void exigirLivre(String identificacao, Usuario usuario) {
        usuarios.buscarPorLoginOuEmail(identificacao)
                .filter(outro -> !Objects.equals(outro.id(), usuario.id()))
                .ifPresent(outro -> {
                    throw new RegraVioladaException("Login ou e-mail já cadastrado");
                });
    }

    private String codificar(String senha) {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new DadoInvalidoException("A senha deve ter ao menos " + TAMANHO_MINIMO_SENHA + " caracteres");
        }
        return codificador.codificar(senha);
    }
}
