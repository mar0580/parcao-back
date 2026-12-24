package com.parcao.notificacoes;

import com.parcao.catalogo.application.CadastroFiliais;
import com.parcao.catalogo.domain.Filial;
import com.parcao.relatorios.application.Relatorios;
import com.parcao.shared.domain.Periodo;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
@ConditionalOnProperty("parcao.email.habilitado")
class ResumoDiario {

    private static final Locale BRASIL = Locale.of("pt", "BR");

    private final Email email;
    private final CadastroFiliais filiais;
    private final Relatorios relatorios;

    ResumoDiario(Email email, CadastroFiliais filiais, Relatorios relatorios) {
        this.email = email;
        this.filiais = filiais;
        this.relatorios = relatorios;
    }

    @Scheduled(cron = "${parcao.email.resumo-cron}")
    void enviar() {
        String corpo = montar(LocalDate.now());
        if (!corpo.isEmpty()) {
            email.enviar("INFO: Relatório diário parcial de vendas", corpo);
        }
    }

    String montar(LocalDate dia) {
        StringBuilder corpo = new StringBuilder();
        filiais.listar().forEach(filial -> acrescentar(corpo, filial, dia));
        return corpo.isEmpty() ? "" : "Data: " + dia.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + corpo;
    }

    private void acrescentar(StringBuilder corpo, Filial filial, LocalDate dia) {
        var vendas = relatorios.vendasPorPagamento(filial.id(), new Periodo(dia, dia));
        if (vendas.isEmpty()) {
            return;
        }
        corpo.append("\n\n").append(filial.nome());
        vendas.forEach(v -> corpo.append("\n- ").append(v.formaPagamento()).append(": ").append(v.quantidade())
                .append(" venda(s), ").append(NumberFormat.getCurrencyInstance(BRASIL).format(v.total())));
    }
}
