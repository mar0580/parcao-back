package com.parcao.catalogo.web;

import com.parcao.catalogo.application.CadastroFormasPagamento;
import com.parcao.catalogo.domain.FormaPagamento;
import com.parcao.shared.domain.Dinheiro;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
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

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/formas-pagamento")
class FormaPagamentoController {

    private final CadastroFormasPagamento cadastro;

    FormaPagamentoController(CadastroFormasPagamento cadastro) {
        this.cadastro = cadastro;
    }

    @GetMapping
    List<FormaPagamentoResponse> listar() {
        return cadastro.listar().stream().map(FormaPagamentoResponse::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    FormaPagamentoResponse criar(@Valid @RequestBody FormaPagamentoRequest request) {
        return FormaPagamentoResponse.de(cadastro.criar(request.paraDominio(null)));
    }

    @PutMapping("/{id}")
    FormaPagamentoResponse alterar(@PathVariable Long id, @Valid @RequestBody FormaPagamentoRequest request) {
        return FormaPagamentoResponse.de(cadastro.alterar(request.paraDominio(id)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void excluir(@PathVariable Long id) {
        cadastro.excluir(id);
    }

    record FormaPagamentoRequest(@NotBlank String nome, @NotNull @PositiveOrZero BigDecimal valorTaxa,
                                 @NotNull @PositiveOrZero BigDecimal percentualTaxa, boolean usaSaldo) {
        FormaPagamento paraDominio(Long id) {
            return new FormaPagamento(id, nome, new Dinheiro(valorTaxa), percentualTaxa, usaSaldo);
        }
    }

    record FormaPagamentoResponse(Long id, String nome, BigDecimal valorTaxa, BigDecimal percentualTaxa, boolean usaSaldo) {
        static FormaPagamentoResponse de(FormaPagamento f) {
            return new FormaPagamentoResponse(f.id(), f.nome(), f.valorTaxa().valor(), f.percentualTaxa(), f.usaSaldo());
        }
    }
}
