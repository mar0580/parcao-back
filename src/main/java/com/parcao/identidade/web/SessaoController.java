package com.parcao.identidade.web;

import com.parcao.identidade.application.Autenticacao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sessoes")
class SessaoController {

    private final Autenticacao autenticacao;

    SessaoController(Autenticacao autenticacao) {
        this.autenticacao = autenticacao;
    }

    @PostMapping
    SessaoResponse entrar(@Valid @RequestBody SessaoRequest request) {
        var sessao = autenticacao.entrar(request.login(), request.senha());
        return new SessaoResponse(sessao.token(), UsuarioResponse.de(sessao.usuario()));
    }

    /** O login aceita nome de usuário ou e-mail. */
    record SessaoRequest(@NotBlank String login, @NotBlank String senha) {
    }

    record SessaoResponse(String token, UsuarioResponse usuario) {
    }
}
