package com.parcao.integracao;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

class MigracaoV2IT extends TesteDeIntegracao {

    private static final String SCHEMA = "parcao_test_migracao";

    @Autowired DataSource dataSource;

    @Test
    void preservaDadosDoFormatoAntigo() {
        try {
            flyway("1").clean();
            flyway("1").migrate();
            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            jdbc.execute("""
                    insert into parcao_test_migracao.filial(id, nome_local) values (1, 'Centro');
                    insert into parcao_test_migracao.produto(id, descricao_produto, quantidade) values (1, 'cocos', 10);
                    insert into parcao_test_migracao.taxa_venda(id, nome_taxa, valor_taxa, percentual_taxa) values (1, 'Saldo cliente', 0, 0), (2, 'Pix', 0, 0);
                    insert into parcao_test_migracao.abastecimento(id, filial_id) values (1, 1), (2, 1);
                    insert into parcao_test_migracao.abastecimento_itens(abastecimento_id, id, quantidade) values (1, 1, 7), (2, 1, 3);
                    insert into parcao_test_migracao.pedido(id, filial_id, cliente_id, taxa_venda_id) values (1, 1, 0, 2);""");
            flyway("2").migrate();
            assertThat(jdbc.queryForObject("select quantidade from parcao_test_migracao.estoque_filial", Integer.class)).isEqualTo(10);
            assertThat(jdbc.queryForList("select nome_taxa from parcao_test_migracao.taxa_venda where usa_saldo", String.class)).containsExactly("Saldo cliente");
            assertThat(jdbc.queryForObject("select count(*) from parcao_test_migracao.pedido where cliente_id is null", Integer.class)).isOne();
        } finally {
            flyway("2").clean();
        }
    }

    private Flyway flyway(String versao) {
        return Flyway.configure().dataSource(dataSource).schemas(SCHEMA).target(versao).cleanDisabled(false).load();
    }
}
