package com.parcao.relatorios.web;

import com.parcao.identidade.domain.UsuarioAutenticado;
import com.parcao.relatorios.application.Relatorios;
import com.parcao.relatorios.application.Relatorios.AgrupamentoPerda;
import com.parcao.relatorios.application.Relatorios.AgrupamentoTempo;
import com.parcao.shared.domain.Periodo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/filiais/{filialId}/relatorios")
class RelatorioController {

    private final Relatorios relatorios;

    RelatorioController(Relatorios relatorios) {
        this.relatorios = relatorios;
    }

    @GetMapping("/pagamentos")
    List<Relatorios.VendaPorPagamento> pagamentos(@PathVariable Long filialId, @RequestParam LocalDate de, @RequestParam LocalDate ate,
                                                  @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuario.exigirAcessoFilial(filialId);
        return relatorios.vendasPorPagamento(filialId, new Periodo(de, ate));
    }

    @GetMapping("/vendas")
    List<Relatorios.Total> vendas(@PathVariable Long filialId, @RequestParam LocalDate de, @RequestParam LocalDate ate,
                                  @RequestParam(defaultValue = "DIA") AgrupamentoTempo por,
                                  @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuario.exigirAcessoFilial(filialId);
        return relatorios.vendas(filialId, new Periodo(de, ate), por);
    }

    @GetMapping("/perdas")
    List<Relatorios.Quantidade> perdas(@PathVariable Long filialId, @RequestParam LocalDate de, @RequestParam LocalDate ate,
                                       @RequestParam(defaultValue = "MES") AgrupamentoPerda por,
                                       @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuario.exigirAcessoFilial(filialId);
        Periodo periodo = new Periodo(de, ate);
        return switch (por) {
            case MES -> relatorios.perdasPorMes(filialId, periodo);
            case PRODUTO -> relatorios.perdasPorProduto(filialId, periodo);
        };
    }
}
