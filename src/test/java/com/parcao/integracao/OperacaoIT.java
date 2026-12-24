package com.parcao.integracao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OperacaoIT extends TesteDeIntegracao {

    private static final String DIA = "de=2026-03-10&ate=2026-03-10";
    private static final String DOIS_MESES = "de=2026-03-01&ate=2026-04-30";

    private String comum;
    private String moderador;

    @BeforeEach
    void sessoes() throws Exception {
        comum = entrar("comum");
        moderador = entrar("moderador");
    }

    private void abastecer(int cocos, int copos) throws Exception {
        enviar(moderador, "/filiais/1/abastecimentos",
                "{\"itens\":[{\"produtoId\":1,\"quantidade\":%d},{\"produtoId\":2,\"quantidade\":%d}]}".formatted(cocos, copos))
                .andExpect(status().isCreated());
    }

    private static String venda(int forma, String cliente, int produto, int quantidade) {
        return "{\"formaPagamentoId\":%d,\"clienteId\":%s,\"itens\":[{\"produtoId\":%d,\"quantidade\":%d}]}".formatted(forma, cliente, produto, quantidade);
    }

    @Test
    void abastecimentoRepetidoProcessaTodosOsProdutos() throws Exception {
        abastecer(10, 5);
        abastecer(1, 2);
        consultar(comum, "/filiais/1/estoque").andExpect(jsonPath("$[0].quantidade").value(11)).andExpect(jsonPath("$[1].quantidade").value(7));
        assertThat(inteiro("select quantidade from produto where id = 1")).isEqualTo(89);
        assertThat(inteiro("select quantidade from produto where id = 2")).isEqualTo(93);
    }

    @Test
    void abastecimentoSemEstoqueGeralNaoMudaNada() throws Exception {
        enviar(moderador, "/filiais/1/abastecimentos", "{\"itens\":[{\"produtoId\":1,\"quantidade\":5},{\"produtoId\":2,\"quantidade\":101}]}")
                .andExpect(status().isConflict());
        assertThat(inteiro("select sum(quantidade) from produto")).isEqualTo(200);
        assertThat(inteiro("select count(*) from estoque_filial")).isZero();
        enviar(comum, "/filiais/1/abastecimentos", "{\"itens\":[{\"produtoId\":1,\"quantidade\":5}]}").andExpect(status().isForbidden());
    }

    @Test
    void vendaCalculaTotalEBaixaEstoqueESaldo() throws Exception {
        abastecer(10, 10);
        enviar(comum, "/filiais/1/vendas", venda(3, "1", 1, 3)).andExpect(status().isCreated()).andExpect(jsonPath("$.total").value(15.0));
        assertThat(inteiro("select saldo_credito::int from cliente")).isEqualTo(5);
        assertThat(inteiro("select quantidade from estoque_filial where produto_id = 1")).isEqualTo(7);
        assertThat(inteiro("select custo_total::int from pedido where user_id = 3")).isEqualTo(6);
    }

    @Test
    void vendaRecusadaNaoMudaNada() throws Exception {
        abastecer(2, 10);
        enviar(comum, "/filiais/1/vendas", venda(3, "1", 1, 3)).andExpect(status().isConflict());
        enviar(comum, "/filiais/1/vendas", venda(3, "1", 2, 7)).andExpect(status().isConflict());
        enviar(comum, "/filiais/1/vendas", venda(3, "null", 1, 1)).andExpect(status().isBadRequest());
        enviar(comum, "/filiais/1/vendas", venda(1, "null", 1, -1)).andExpect(status().isBadRequest());
        enviar(comum, "/filiais/2/vendas", venda(1, "null", 1, 1)).andExpect(status().isForbidden());
        assertThat(inteiro("select saldo_credito::int from cliente")).isEqualTo(20);
        assertThat(inteiro("select sum(quantidade) from estoque_filial")).isEqualTo(12);
        assertThat(inteiro("select count(*) from pedido")).isZero();
    }

    @Test
    void vendasSimultaneasNaoVendemAlemDoEstoque() throws Exception {
        abastecer(3, 1);
        List<Callable<Integer>> vendas = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            vendas.add(() -> enviar(comum, "/filiais/1/vendas", venda(1, "null", 1, 1)).andReturn().getResponse().getStatus());
        }
        List<Integer> respostas = new ArrayList<>();
        try (var executor = Executors.newFixedThreadPool(8)) {
            for (var futuro : executor.invokeAll(vendas)) {
                respostas.add(futuro.get());
            }
        }
        assertThat(respostas).filteredOn(s -> s == 201).hasSize(3);
        assertThat(respostas).filteredOn(s -> s == 409).hasSize(5);
    }

    @Test
    void mantemClientes() throws Exception {
        String corpo = "{\"nome\":\"Bia\",\"telefone\":\"5188\",\"saldo\":0}";
        enviar(comum, "/clientes", corpo).andExpect(status().isForbidden());
        enviar(moderador, "/clientes", corpo).andExpect(status().isCreated());
        enviar(moderador, "/clientes", corpo).andExpect(status().isConflict());
        chamar(moderador, HttpMethod.PUT, "/clientes/2", "{\"nome\":\"Bia\",\"telefone\":\"5199\",\"saldo\":0}").andExpect(status().isConflict());
        consultar(comum, "/clientes?comSaldo=true").andExpect(jsonPath("$", hasSize(1)));
        chamar(moderador, HttpMethod.DELETE, "/clientes/2", null).andExpect(status().isForbidden());
        chamar(entrar("admin"), HttpMethod.DELETE, "/clientes/2", null).andExpect(status().isNoContent());
    }

    @Test
    void registroEmUsoNaoPodeSerExcluido() throws Exception {
        abastecer(5, 5);
        enviar(comum, "/filiais/1/vendas", venda(1, "null", 1, 1)).andExpect(status().isCreated());
        chamar(entrar("admin"), HttpMethod.DELETE, "/produtos/1", null).andExpect(status().isConflict());
        chamar(entrar("admin"), HttpMethod.DELETE, "/usuarios/3", null).andExpect(status().isConflict());
    }

    @Test
    void fechaCaixa() throws Exception {
        String corpo = "{\"observacao\":\"ok\",\"itens\":[{\"produtoId\":1,\"inicio\":10,\"entrada\":0,\"perda\":1,\"quantidadeFinal\":%d}]}";
        enviar(comum, "/filiais/1/fechamentos", corpo.formatted(10)).andExpect(status().isBadRequest());
        enviar(comum, "/filiais/1/fechamentos", corpo.formatted(8)).andExpect(status().isCreated());
        assertThat(inteiro("select count(*) from fechamento_caixa_itens")).isOne();
    }

    // ---- mesmos dados e números registrados antes da refatoração ----

    private void historico() {
        pedido(1, 1, "10.00", "2026-03-10 10:00", 1, 2, "5.00", "4.00");
        pedido(2, 2, "9.00", "2026-03-10 11:00", 2, 3, "3.00", "3.00");
        pedido(3, 1, "5.00", "2026-04-05 11:00", 1, 1, "5.00", "2.00");
        jdbc.execute("insert into fechamento_caixa(id, filial_id, observacao, date_fechamento_caixa) values (1,1,'sol','2026-03-10 20:00'),(2,1,null,'2026-04-05 20:00')");
        jdbc.execute("insert into fechamento_caixa_itens(fechamento_caixa_id,produto_id,inicio,entrada,perda,quantidade_final) values (1,1,10,5,1,12),(1,2,10,0,0,7),(2,1,12,0,2,9)");
    }

    private void pedido(int id, int forma, String total, String data, int produto, int quantidade, String unitario, String custo) {
        jdbc.update("insert into pedido(id, filial_id, taxa_venda_id, valor_total, custo_total, date_pedido) values (?,1,?,?::numeric,?::numeric,?::timestamp)", id, forma, total, custo, data);
        jdbc.update("insert into pedido_itens(pedido_id,produto_id,quantidade,valor_unitario,valor_total,custo_total) values (?,?,?,?::numeric,?::numeric,?::numeric)", id, produto, quantidade, unitario, total, custo);
    }

    @Test
    void controleDiarioMantemOsNumerosAnteriores() throws Exception {
        historico();
        consultar(comum, "/filiais/1/controle-diario?produto=1&" + DIA).andExpect(status().isOk())
                .andExpect(jsonPath("$.inicio").value(10)).andExpect(jsonPath("$.entrada").value(5))
                .andExpect(jsonPath("$.perda").value(1)).andExpect(jsonPath("$.quantidadeFinal").value(12))
                .andExpect(jsonPath("$.saida").value(2)).andExpect(jsonPath("$.observacao").value("sol"))
                .andExpect(jsonPath("$.preco").value(5.0)).andExpect(jsonPath("$.total").value(10.0))
                .andExpect(jsonPath("$.custoVendido").value(4.0)).andExpect(jsonPath("$.margemProduto").value(4.0))
                .andExpect(jsonPath("$.totalCoco").value(9.0)).andExpect(jsonPath("$.totalBruto").value(19.0))
                .andExpect(jsonPath("$.totalLiquido").value(6.0));
    }

    @Test
    void controleDiarioFuncionaComVariasVendasDoMesmoProduto() throws Exception {
        historico();
        pedido(4, 1, "5.00", "2026-03-10 12:00", 1, 1, "5.00", "2.00");
        consultar(comum, "/filiais/1/controle-diario?produto=1&" + DIA).andExpect(status().isOk())
                .andExpect(jsonPath("$.preco").value(5.0)).andExpect(jsonPath("$.custoVendido").value(6.0))
                .andExpect(jsonPath("$.totalLiquido").value(11.0));
        consultar(comum, "/filiais/1/controle-diario?produto=1&de=2026-01-01&ate=2026-01-02").andExpect(status().isNotFound());
    }

    @Test
    void relatoriosMantemOsNumerosAnteriores() throws Exception {
        historico();
        String base = "/filiais/1/relatorios";
        consultar(comum, base + "/pagamentos?" + DIA).andExpect(jsonPath("$[0].formaPagamento").value("Dinheiro"))
                .andExpect(jsonPath("$[0].quantidade").value(1)).andExpect(jsonPath("$[0].total").value(10.0))
                .andExpect(jsonPath("$[1].total").value(9.0));
        consultar(comum, base + "/vendas?" + DIA).andExpect(jsonPath("$[0].chave").value("2026-03-10")).andExpect(jsonPath("$[0].total").value(19.0));
        consultar(comum, base + "/vendas?por=MES&" + DOIS_MESES).andExpect(jsonPath("$[0].total").value(19.0))
                .andExpect(jsonPath("$[1].chave").value("2026-04")).andExpect(jsonPath("$[1].total").value(5.0));
        consultar(comum, base + "/perdas?" + DOIS_MESES).andExpect(jsonPath("$[0].quantidade").value(1)).andExpect(jsonPath("$[1].quantidade").value(2));
        consultar(comum, base + "/perdas?por=PRODUTO&" + DOIS_MESES).andExpect(jsonPath("$[?(@.chave=='cocos')].quantidade").value(3));
        consultar(comum, base + "/vendas?de=ontem&ate=hoje").andExpect(status().isBadRequest());
        consultar(comum, "/filiais/2/relatorios/vendas?" + DIA).andExpect(status().isForbidden());
    }
}
