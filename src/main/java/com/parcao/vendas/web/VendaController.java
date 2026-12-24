package com.parcao.vendas.web;

import com.parcao.estoque.application.ItemSolicitado;
import com.parcao.identidade.domain.UsuarioAutenticado;
import com.parcao.vendas.application.RegistrarVenda;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/filiais/{filialId}/vendas")
class VendaController {

    private final RegistrarVenda registrarVenda;

    VendaController(RegistrarVenda registrarVenda) {
        this.registrarVenda = registrarVenda;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    VendaResponse registrar(@PathVariable Long filialId, @Valid @RequestBody VendaRequest r,
                            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuario.exigirAcessoFilial(filialId);
        var itens = r.itens().stream().map(i -> new ItemSolicitado(i.produtoId(), i.quantidade())).toList();
        var recibo = registrarVenda.executar(
                new RegistrarVenda.Pedido(filialId, usuario.id(), r.clienteId(), r.formaPagamentoId(), itens));
        return new VendaResponse(recibo.id(), recibo.total().valor());
    }

    record VendaRequest(@NotNull Long formaPagamentoId, Long clienteId, @NotEmpty List<@Valid ItemRequest> itens) {
    }

    record ItemRequest(@NotNull Long produtoId, @Positive int quantidade) {
    }

    record VendaResponse(Long id, BigDecimal total) {
    }
}
