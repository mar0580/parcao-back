package com.parcao.catalogo.web;

import com.parcao.catalogo.application.CadastroFiliais;
import com.parcao.catalogo.domain.Filial;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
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

@RestController
@RequestMapping("/api/v1/filiais")
class FilialController {

    private final CadastroFiliais cadastro;

    FilialController(CadastroFiliais cadastro) {
        this.cadastro = cadastro;
    }

    @GetMapping
    List<FilialResponse> listar() {
        return cadastro.listar().stream().map(FilialResponse::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    FilialResponse criar(@Valid @RequestBody FilialRequest request) {
        return FilialResponse.de(cadastro.criar(request.paraDominio(null)));
    }

    @PutMapping("/{id}")
    FilialResponse alterar(@PathVariable Long id, @Valid @RequestBody FilialRequest request) {
        return FilialResponse.de(cadastro.alterar(request.paraDominio(id)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void excluir(@PathVariable Long id) {
        cadastro.excluir(id);
    }

    record FilialRequest(@NotBlank String nome, @NotBlank String descricao) {
        Filial paraDominio(Long id) {
            return new Filial(id, nome, descricao);
        }
    }

    record FilialResponse(Long id, String nome, String descricao) {
        static FilialResponse de(Filial f) {
            return new FilialResponse(f.id(), f.nome(), f.descricao());
        }
    }
}
