package com.parcao.integracao;

import com.parcao.dto.ControleDiarioValoresDTO;
import com.parcao.dto.EstatisticaDTO;
import com.parcao.service.IEstatisticaService;
import com.parcao.service.IVendaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Fixa o comportamento anterior a refatoracao. */
@SpringBootTest
@ActiveProfiles("integracao")
@Import(BancoDeTesteConfig.class)
@Transactional
class RelatoriosLegadoIT {

    private static final String DIA = "2026-03-10";

    @Autowired JdbcTemplate jdbc;
    @Autowired IEstatisticaService estatisticas;
    @Autowired IVendaService vendas;

    @BeforeEach
    void dados() {
        jdbc.execute("insert into filial(id, nome_local) values (1, 'Centro')");
        jdbc.execute("insert into produto(id, descricao_produto, quantidade, valor_unitario, valor_custo_unitario) values (1,'cocos',100,5,2),(2,'Copo 300ml',100,3,1)");
        jdbc.execute("insert into taxa_venda(id, nome_taxa, valor_taxa, percentual_taxa) values (1,'Dinheiro',0,0),(2,'Pix',0,0)");
        pedido(1, 1, "10.00", "2026-03-10 10:00", 1, 2, "5.00", "4.00");
        pedido(2, 2, "9.00", "2026-03-10 11:00", 2, 3, "3.00", "3.00");
        pedido(3, 1, "5.00", "2026-04-05 11:00", 1, 1, "5.00", "2.00");
        jdbc.execute("insert into fechamento_caixa(id, filial_id, date_fechamento_caixa) values (1,1,'2026-03-10 20:00'),(2,1,'2026-04-05 20:00')");
        jdbc.execute("insert into fechamento_caixa_itens(fechamento_caixa_id,id,inicio,entrada,perda,quantidade_final) values (1,1,10,5,1,12),(1,2,10,0,0,7),(2,1,12,0,2,9)");
    }

    private void pedido(int id, int taxa, String total, String data, int produto, int qtd, String unitario, String custo) {
        jdbc.update("insert into pedido(id, filial_id, taxa_venda_id, valor_total, custo_total, date_pedido) values (?,1,?,?::numeric,?::numeric,?::timestamp)", id, taxa, total, custo, data);
        jdbc.update("insert into pedido_itens(pedido_id,id,quantidade,valor_unitario,valor_total,custo_total) values (?,?,?,?::numeric,?::numeric,?::numeric)", id, produto, qtd, unitario, total, custo);
    }

    @Test
    void agrupaVendasPorFormaDePagamento() throws Exception {
        assertThat(estatisticas.selectEstatisticaPorTipoPagamento(1L, DIA, DIA))
                .extracting(EstatisticaDTO::getEstatisticaNomeTaxa, EstatisticaDTO::getEstatisticaQuantidadeVendaTipoPagamento, EstatisticaDTO::getEstatisticaValorTotalVendaTipoPagamento)
                .containsExactlyInAnyOrder(org.assertj.core.groups.Tuple.tuple("Dinheiro", 1, 10), org.assertj.core.groups.Tuple.tuple("Pix", 1, 9));
    }

    @Test
    void somaVendasPorDiaEPorMes() throws Exception {
        assertThat(estatisticas.selectTotalVendasDiaria(1L, DIA, DIA)).singleElement()
                .satisfies(e -> assertThat(e.getEstatisticaValorTotalVendaTipoPagamento()).isEqualTo(19));
        assertThat(estatisticas.selectTotalVendasMensais(1L, "2026-03-01", "2026-04-30"))
                .extracting(EstatisticaDTO::getEstatisticaValorTotalVendaTipoPagamento).containsExactlyInAnyOrder(19, 5);
    }

    @Test
    void somaPerdas() throws Exception {
        assertThat(estatisticas.selectPerdasPorMes(1L, "2026-03-01", "2026-04-30"))
                .extracting(EstatisticaDTO::getQuantidadePerda).containsExactlyInAnyOrder(1, 2);
        assertThat(estatisticas.selectPerdasPorProduto(1L, "2026-03-01", "2026-04-30"))
                .extracting(EstatisticaDTO::getNomeProduto, EstatisticaDTO::getQuantidadePerda)
                .containsExactlyInAnyOrder(org.assertj.core.groups.Tuple.tuple("cocos", 3), org.assertj.core.groups.Tuple.tuple("Copo 300ml", 0));
    }

    @Test
    void calculaControleDiarioComUmaVendaPorProduto() throws Exception {
        ControleDiarioValoresDTO c = vendas.buscaSomatorioVendaProduto(1L, 1L, DIA, DIA);
        assertThat(List.of(c.getInicio(), c.getEntrada(), c.getPerda(), c.getQuantidadeFinal(), c.getSaida())).containsExactly(10, 5, 1, 12, 2);
        assertThat(c.getPreco()).isEqualByComparingTo("5");
        assertThat(c.getTotal()).isEqualByComparingTo("10");
        assertThat(c.getTotalCusto()).isEqualByComparingTo("4");
        assertThat(c.getTotalCoco()).isEqualByComparingTo("9");
        assertThat(c.getValorTotalBrutoPeriodo()).isEqualByComparingTo("19");
        assertThat(c.getValorTotaLiquidoPeriodo()).isEqualByComparingTo("6");
    }

    @Test
    void controleDiarioFalhaComDuasVendasDoMesmoProduto() {
        pedido(4, 1, "5.00", "2026-03-10 12:00", 1, 1, "5.00", "2.00");
        assertThatThrownBy(() -> vendas.buscaSomatorioVendaProduto(1L, 1L, DIA, DIA))
                .hasStackTraceContaining("more than one row returned by a subquery");
    }
}
