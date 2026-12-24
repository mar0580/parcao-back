package com.parcao.notificacoes;

import com.parcao.catalogo.application.CadastroFiliais;
import com.parcao.estoque.domain.EstoqueBaixo;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@ConditionalOnProperty("parcao.email.habilitado")
class AvisoEstoqueBaixo {

    private final Email email;
    private final CadastroFiliais filiais;

    AvisoEstoqueBaixo(Email email, CadastroFiliais filiais) {
        this.email = email;
        this.filiais = filiais;
    }

    /** Só depois de a venda ser gravada, e sem segurar a resposta ao caixa. */
    @Async
    @TransactionalEventListener
    public void avisar(EstoqueBaixo evento) {
        email.enviar("ATENÇÃO: Estoque baixo", "Filial: %s%nProduto: %s%nRestante: %d"
                .formatted(filiais.buscar(evento.filialId()).nome(), evento.produto(), evento.restante()));
    }
}
