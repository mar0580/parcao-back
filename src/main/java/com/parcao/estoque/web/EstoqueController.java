package com.parcao.estoque.web;

import com.parcao.estoque.application.AbastecerFilial;
import com.parcao.estoque.application.ItemSolicitado;
import com.parcao.estoque.domain.EstoqueFilial;
import com.parcao.identidade.domain.UsuarioAutenticado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/filiais/{filialId}")
class EstoqueController {

    private final AbastecerFilial abastecerFilial;

    EstoqueController(AbastecerFilial abastecerFilial) {
        this.abastecerFilial = abastecerFilial;
    }

    @GetMapping("/estoque")
    List<EstoqueFilial.Posicao> consultar(@PathVariable Long filialId, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuario.exigirAcessoFilial(filialId);
        return abastecerFilial.consultar(filialId);
    }

    @PostMapping("/abastecimentos")
    @ResponseStatus(HttpStatus.CREATED)
    AbastecimentoResponse abastecer(@PathVariable Long filialId, @Valid @RequestBody AbastecimentoRequest request,
                                    @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuario.exigirAcessoFilial(filialId);
        var itens = request.itens().stream().map(i -> new ItemSolicitado(i.produtoId(), i.quantidade())).toList();
        return new AbastecimentoResponse(abastecerFilial.executar(filialId, usuario.id(), itens));
    }

    record AbastecimentoRequest(@NotEmpty List<@Valid ItemRequest> itens) {
    }

    record ItemRequest(@NotNull Long produtoId, @Positive int quantidade) {
    }

    record AbastecimentoResponse(Long id) {
    }
}
