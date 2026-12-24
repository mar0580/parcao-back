package com.parcao.identidade.web;

import com.parcao.identidade.application.CadastroUsuarios;
import com.parcao.identidade.domain.Perfil;
import com.parcao.identidade.domain.UsuarioAutenticado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/usuarios")
class UsuarioController {

    private final CadastroUsuarios cadastro;

    UsuarioController(CadastroUsuarios cadastro) {
        this.cadastro = cadastro;
    }

    @GetMapping
    List<UsuarioResponse> listar() {
        return cadastro.listar().stream().map(UsuarioResponse::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    UsuarioResponse criar(@Valid @RequestBody NovoUsuarioRequest r) {
        return UsuarioResponse.de(cadastro.criar(r.login(), r.nome(), r.email(), r.senha(), r.perfis(), r.filiais()));
    }

    @PutMapping("/{id}")
    UsuarioResponse alterar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest r,
                            @AuthenticationPrincipal UsuarioAutenticado solicitante) {
        return UsuarioResponse.de(cadastro.alterar(id, r.nome(), r.email(), r.perfis(), r.filiais(), solicitante.id()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void excluir(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado solicitante) {
        cadastro.excluir(id, solicitante.id());
    }

    @PutMapping("/me/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void trocarSenha(@Valid @RequestBody SenhaRequest r, @AuthenticationPrincipal UsuarioAutenticado solicitante) {
        cadastro.trocarSenha(solicitante.id(), r.atual(), r.nova());
    }

    record NovoUsuarioRequest(@NotBlank @Size(max = 20) String login, @NotBlank @Size(max = 50) String nome,
                              @NotBlank @Email @Size(max = 50) String email, @NotBlank @Size(max = 72) String senha,
                              @NotEmpty Set<Perfil> perfis, @NotNull Set<Long> filiais) {
    }

    record UsuarioRequest(@NotBlank @Size(max = 50) String nome, @NotBlank @Email @Size(max = 50) String email,
                          @NotEmpty Set<Perfil> perfis, @NotNull Set<Long> filiais) {
    }

    record SenhaRequest(@NotBlank String atual, @NotBlank @Size(max = 72) String nova) {
    }
}
