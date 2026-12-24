package com.parcao.vendas.web;

import com.parcao.shared.domain.Dinheiro;
import com.parcao.vendas.application.CadastroClientes;
import com.parcao.vendas.domain.Cliente;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/clientes")
class ClienteController {

    private final CadastroClientes cadastro;

    ClienteController(CadastroClientes cadastro) {
        this.cadastro = cadastro;
    }

    @GetMapping
    List<ClienteResponse> listar(@RequestParam(defaultValue = "false") boolean comSaldo) {
        return cadastro.listar(comSaldo).stream().map(ClienteResponse::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ClienteResponse criar(@Valid @RequestBody ClienteRequest request) {
        return ClienteResponse.de(cadastro.criar(request.paraDominio(null)));
    }

    @PutMapping("/{id}")
    ClienteResponse alterar(@PathVariable Long id, @Valid @RequestBody ClienteRequest request) {
        return ClienteResponse.de(cadastro.alterar(request.paraDominio(id)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void excluir(@PathVariable Long id) {
        cadastro.excluir(id);
    }

    record ClienteRequest(@NotBlank String nome, @NotBlank String telefone, @NotNull @PositiveOrZero BigDecimal saldo) {
        Cliente paraDominio(Long id) {
            return new Cliente(id, nome, telefone, new Dinheiro(saldo));
        }
    }

    record ClienteResponse(Long id, String nome, String telefone, BigDecimal saldo) {
        static ClienteResponse de(Cliente c) {
            return new ClienteResponse(c.id(), c.nome(), c.telefone(), c.saldo().valor());
        }
    }
}
