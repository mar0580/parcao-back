package com.parcao.catalogo.web;

import com.parcao.catalogo.application.CadastroProdutos;
import com.parcao.catalogo.domain.Produto;
import com.parcao.shared.domain.Dinheiro;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
@RequestMapping("/api/v1/produtos")
class ProdutoController {

    private final CadastroProdutos cadastro;

    ProdutoController(CadastroProdutos cadastro) {
        this.cadastro = cadastro;
    }

    @GetMapping
    List<ProdutoResponse> listar() {
        return cadastro.listar().stream().map(ProdutoResponse::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ProdutoResponse criar(@Valid @RequestBody NovoProdutoRequest r) {
        return ProdutoResponse.de(cadastro.criar(r.descricao(), new Dinheiro(r.preco()), new Dinheiro(r.custo()), r.estoque()));
    }

    @PutMapping("/{id}")
    ProdutoResponse alterar(@PathVariable Long id, @Valid @RequestBody ProdutoRequest r) {
        return ProdutoResponse.de(cadastro.alterar(id, r.descricao(), new Dinheiro(r.preco()), new Dinheiro(r.custo())));
    }

    @PostMapping("/{id}/entradas")
    ProdutoResponse registrarEntrada(@PathVariable Long id, @Valid @RequestBody EntradaRequest r) {
        return ProdutoResponse.de(cadastro.registrarEntrada(id, r.quantidade()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void excluir(@PathVariable Long id) {
        cadastro.excluir(id);
    }

    record NovoProdutoRequest(@NotBlank String descricao, @NotNull @PositiveOrZero BigDecimal preco,
                              @NotNull @Positive BigDecimal custo, @PositiveOrZero int estoque) {
    }

    record ProdutoRequest(@NotBlank String descricao, @NotNull @PositiveOrZero BigDecimal preco,
                          @NotNull @Positive BigDecimal custo) {
    }

    record EntradaRequest(@Positive int quantidade) {
    }

    record ProdutoResponse(Long id, String descricao, BigDecimal preco, BigDecimal custo, int estoque) {
        static ProdutoResponse de(Produto p) {
            return new ProdutoResponse(p.id(), p.descricao(), p.preco().valor(), p.custo().valor(), p.estoque());
        }
    }
}
