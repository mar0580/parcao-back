package com.parcao.identidade.application;

import com.parcao.identidade.domain.CodificadorSenha;
import com.parcao.identidade.domain.Tokens;
import com.parcao.identidade.domain.Usuario;
import com.parcao.identidade.domain.UsuarioAutenticado;
import com.parcao.identidade.domain.Usuarios;
import com.parcao.shared.domain.NaoAutenticadoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class Autenticacao {

    private final Usuarios usuarios;
    private final CodificadorSenha codificador;
    private final Tokens tokens;

    public Autenticacao(Usuarios usuarios, CodificadorSenha codificador, Tokens tokens) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.tokens = tokens;
    }

    public Sessao entrar(String identificacao, String senha) {
        return usuarios.buscarPorLoginOuEmail(identificacao)
                .filter(usuario -> codificador.confere(senha, usuario.senhaCodificada()))
                .map(usuario -> new Sessao(tokens.emitir(usuario), usuario))
                .orElseThrow(() -> new NaoAutenticadoException("Usuário ou senha inválidos"));
    }

    /** Lê o usuário do banco: perda de perfil ou exclusão valem na requisição seguinte. */
    public Optional<UsuarioAutenticado> autenticar(String token) {
        return tokens.ler(token).flatMap(usuarios::buscar).map(UsuarioAutenticado::de);
    }

    public record Sessao(String token, Usuario usuario) {
    }
}
