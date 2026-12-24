package com.parcao;

import com.parcao.caixa.domain.ControleDiario;
import com.parcao.caixa.domain.Fechamento;
import com.parcao.caixa.domain.ResumoProduto;
import com.parcao.catalogo.domain.Produto;
import com.parcao.estoque.application.ItemSolicitado;
import com.parcao.identidade.domain.Perfil;
import com.parcao.identidade.domain.UsuarioAutenticado;
import com.parcao.shared.domain.AcessoNegadoException;
import com.parcao.shared.domain.DadoInvalidoException;
import com.parcao.shared.domain.Dinheiro;
import com.parcao.shared.domain.NaoEncontradoException;
import com.parcao.shared.domain.Periodo;
import com.parcao.shared.domain.RegraVioladaException;
import com.parcao.vendas.domain.Cliente;
import com.parcao.vendas.domain.Venda;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DominioTest {

    private static final Dinheiro CINCO = Dinheiro.de("5");
    private static final Dinheiro DOIS = Dinheiro.de("2");

    @Test
    void produtoMovimentaEstoqueSemFicarNegativo() {
        Produto produto = new Produto(1L, "Copo", CINCO, DOIS, 10);
        assertThat(produto.receber(5).estoque()).isEqualTo(15);
        assertThat(produto.retirar(10).estoque()).isZero();
        assertThatThrownBy(() -> produto.retirar(11)).isInstanceOf(RegraVioladaException.class).hasMessageContaining("Copo");
        assertThatThrownBy(() -> produto.receber(0)).isInstanceOf(DadoInvalidoException.class);
    }

    @Test
    void alterarProdutoPreservaEstoque() {
        assertThat(new Produto(1L, "Copo", CINCO, DOIS, 10).alterar("Copo 300", DOIS, DOIS).estoque()).isEqualTo(10);
    }

    @Test
    void clienteDebitaAteOSaldo() {
        Cliente cliente = new Cliente(1L, "Ana", "5199", CINCO);
        assertThat(cliente.debitar(CINCO).saldo()).isEqualTo(Dinheiro.ZERO);
        assertThatThrownBy(() -> cliente.debitar(Dinheiro.de("5.01"))).isInstanceOf(RegraVioladaException.class);
    }

    @Test
    void vendaSomaTotalECusto() {
        Venda venda = new Venda(1L, 1L, null, 1L, List.of(
                new Venda.Item(1L, "cocos", 2, CINCO, DOIS), new Venda.Item(2L, "Copo", 3, Dinheiro.de("3.10"), Dinheiro.de("1"))));
        assertThat(venda.total()).isEqualTo(Dinheiro.de("19.30"));
        assertThat(venda.custo()).isEqualTo(Dinheiro.de("7"));
        assertThatThrownBy(() -> new Venda(1L, 1L, null, 1L, List.of())).isInstanceOf(DadoInvalidoException.class);
    }

    @Test
    void itensRepetidosSaoSomadosEOrdenados() {
        assertThat(ItemSolicitado.agrupar(List.of(new ItemSolicitado(2L, 1), new ItemSolicitado(1L, 1), new ItemSolicitado(2L, 3))))
                .containsExactly(new ItemSolicitado(1L, 1), new ItemSolicitado(2L, 4));
    }

    @Test
    void periodoIncluiODiaFinalInteiro() {
        LocalDate dia = LocalDate.of(2026, 3, 10);
        assertThat(new Periodo(dia, dia).fimExclusivo()).isEqualTo("2026-03-11T00:00");
        assertThatThrownBy(() -> new Periodo(dia, dia.minusDays(1))).isInstanceOf(DadoInvalidoException.class);
    }

    @Test
    void fechamentoRecusaContagemImpossivelOuRepetida() {
        assertThatThrownBy(() -> new Fechamento.Contagem(1L, 5, 0, 1, 5)).isInstanceOf(DadoInvalidoException.class);
        var contagem = new Fechamento.Contagem(1L, 5, 0, 0, 5);
        assertThatThrownBy(() -> new Fechamento(1L, 1L, null, List.of(contagem, contagem))).isInstanceOf(DadoInvalidoException.class);
    }

    @Test
    void controleDiarioUsaPrecoMedioQuandoOProdutoMudaDePreco() {
        // 2 unidades a 5,00 e 2 a 7,00
        var resumo = new ResumoProduto(1L, "Copo", new BigDecimal("7"), BigDecimal.ONE, 1, 10, 0, 0, 6, 4, new BigDecimal("24"), new BigDecimal("4"));
        var controle = ControleDiario.de(1L, List.of(resumo), List.of());
        assertThat(controle.totalBruto()).isEqualTo(Dinheiro.de("24"));
        assertThat(controle.totalLiquido()).isEqualTo(Dinheiro.de("20"));
        assertThatThrownBy(() -> ControleDiario.de(9L, List.of(resumo), List.of())).isInstanceOf(NaoEncontradoException.class);
    }

    @Test
    void somenteAdminAcessaFilialAlheia() {
        assertThatCode(() -> new UsuarioAutenticado(1L, Set.of(Perfil.ADMIN), Set.of()).exigirAcessoFilial(2L)).doesNotThrowAnyException();
        assertThatThrownBy(() -> new UsuarioAutenticado(1L, Set.of(Perfil.USER), Set.of(1L)).exigirAcessoFilial(2L))
                .isInstanceOf(AcessoNegadoException.class);
    }
}
