package com.parcao.caixa.web;

import com.parcao.caixa.application.FecharCaixa;
import com.parcao.caixa.domain.ControleDiario;
import com.parcao.caixa.domain.Fechamento;
import com.parcao.caixa.domain.ResumoProduto;
import com.parcao.identidade.domain.UsuarioAutenticado;
import com.parcao.shared.domain.Dinheiro;
import com.parcao.shared.domain.Periodo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/filiais/{filialId}")
class CaixaController {

    private final FecharCaixa fecharCaixa;

    CaixaController(FecharCaixa fecharCaixa) {
        this.fecharCaixa = fecharCaixa;
    }

    @PostMapping("/fechamentos")
    @ResponseStatus(HttpStatus.CREATED)
    FechamentoResponse fechar(@PathVariable Long filialId, @Valid @RequestBody FechamentoRequest r,
                              @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuario.exigirAcessoFilial(filialId);
        var contagens = r.itens().stream()
                .map(i -> new Fechamento.Contagem(i.produtoId(), i.inicio(), i.entrada(), i.perda(), i.quantidadeFinal()))
                .toList();
        return new FechamentoResponse(fecharCaixa.executar(new Fechamento(filialId, usuario.id(), r.observacao(), contagens)));
    }

    @GetMapping("/controle-diario")
    ControleDiarioResponse consultar(@PathVariable Long filialId, @RequestParam Long produto, @RequestParam LocalDate de,
                                     @RequestParam LocalDate ate, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuario.exigirAcessoFilial(filialId);
        return ControleDiarioResponse.de(fecharCaixa.consultar(filialId, produto, new Periodo(de, ate)));
    }

    record FechamentoRequest(@Size(max = 255) String observacao, @NotEmpty List<@Valid ContagemRequest> itens) {
    }

    record ContagemRequest(@NotNull Long produtoId, @PositiveOrZero int inicio, @PositiveOrZero int entrada,
                           @PositiveOrZero int perda, @PositiveOrZero int quantidadeFinal) {
    }

    record FechamentoResponse(Long id) {
    }

    record ControleDiarioResponse(Long produtoId, int inicio, int entrada, int perda, int quantidadeFinal, int saida,
                                  String observacao, BigDecimal preco, BigDecimal total, BigDecimal custoVendido,
                                  BigDecimal margemProduto, BigDecimal totalCoco, BigDecimal totalBruto, BigDecimal totalLiquido) {

        static ControleDiarioResponse de(ControleDiario c) {
            ResumoProduto p = c.produto();
            return new ControleDiarioResponse(p.produtoId(), p.inicio(), p.entrada(), p.perda(), p.quantidadeFinal(), p.saida(),
                    String.join("; ", c.observacoes()), new Dinheiro(p.precoUnitario()).valor(), p.totalPelaSaida().valor(),
                    new Dinheiro(p.custoVendido()).valor(), c.margemProduto().valor(), c.totalDerivadosDoCoco().valor(),
                    c.totalBruto().valor(), c.totalLiquido().valor());
        }
    }
}
