package com.parcao.notificacoes;

import com.parcao.catalogo.application.CadastroFiliais;
import com.parcao.catalogo.domain.Filial;
import com.parcao.estoque.domain.EstoqueBaixo;
import com.parcao.relatorios.application.Relatorios;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificacoesTest {

    private final JavaMailSender sender = mock();
    private final CadastroFiliais filiais = mock();
    private final Relatorios relatorios = mock();
    private final Email email = new Email(sender, "de@parcao.com", "para@parcao.com", "copia@parcao.com");
    private final ResumoDiario resumo = new ResumoDiario(email, filiais, relatorios);

    @Test
    void avisaEstoqueBaixo() {
        when(filiais.buscar(1L)).thenReturn(new Filial(1L, "Centro", "Praça"));
        new AvisoEstoqueBaixo(email, filiais).avisar(new EstoqueBaixo(1L, "cocos", 2));
        assertThat(enviado().getText()).contains("Centro", "cocos", "Restante: 2");
        assertThat(enviado().getTo()).containsExactly("para@parcao.com");
    }

    @Test
    void resumoTrazSomenteFiliaisComVenda() {
        when(filiais.listar()).thenReturn(List.of(new Filial(1L, "Centro", "Praça"), new Filial(2L, "Praia", "Orla")));
        when(relatorios.vendasPorPagamento(eq(1L), any()))
                .thenReturn(List.of(new Relatorios.VendaPorPagamento("Pix", 3, new BigDecimal("1234.50"))));
        assertThat(resumo.montar(LocalDate.of(2026, 3, 10)))
                .contains("10/03/2026", "Centro", "Pix: 3 venda(s)", "1.234,50").doesNotContain("Praia");
        resumo.enviar();
        assertThat(enviado().getSubject()).contains("Relatório diário");
    }

    @Test
    void semVendasNaoEnviaResumo() {
        when(filiais.listar()).thenReturn(List.of(new Filial(1L, "Centro", "Praça")));
        resumo.enviar();
        verify(sender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void falhaNoEnvioNaoInterrompeAOperacao() {
        doThrow(new MailSendException("fora do ar")).when(sender).send(any(SimpleMailMessage.class));
        assertThatCode(() -> email.enviar("a", "b")).doesNotThrowAnyException();
    }

    private SimpleMailMessage enviado() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(sender).send(captor.capture());
        return captor.getValue();
    }
}
