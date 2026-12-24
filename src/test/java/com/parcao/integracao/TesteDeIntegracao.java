package com.parcao.integracao;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("integracao")
@Import(BancoDeTesteConfig.class)
abstract class TesteDeIntegracao {

    static final String SENHA = "senha123";
    private static final String SENHA_CODIFICADA = new BCryptPasswordEncoder(4).encode(SENHA);

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired JsonMapper json;

    /** Usuários: 1 admin, 2 moderador e 3 comum, os dois últimos só da filial 1. */
    @BeforeEach
    void prepararDados() {
        assertThat(jdbc.queryForObject("select current_schema()", String.class)).isEqualTo("parcao_test");
        jdbc.execute("truncate users, filial, produto, taxa_venda, cliente, pedido, abastecimento, fechamento_caixa restart identity cascade");
        jdbc.execute("insert into filial(nome_local, descricao_local) values ('Centro','Praça'), ('Praia','Orla')");
        jdbc.execute("insert into produto(descricao_produto, quantidade, valor_unitario, valor_custo_unitario) values ('cocos',100,5,2),('Copo 300ml',100,3,1)");
        jdbc.execute("insert into taxa_venda(nome_taxa, valor_taxa, percentual_taxa, usa_saldo) values ('Dinheiro',0,0,false),('Pix',0,0,false),('Saldo',0,0,true)");
        jdbc.execute("insert into cliente(nome_cliente, telefone, saldo_credito) values ('Ana','5199',20)");
        for (String login : new String[]{"admin", "moderador", "comum"}) {
            jdbc.update("insert into users(user_name, nome_completo, email, password) values (?,?,?,?)", login, login, login + "@parcao.com", SENHA_CODIFICADA);
        }
        jdbc.execute("insert into user_roles select 1, id from roles where name='ROLE_ADMIN'");
        jdbc.execute("insert into user_roles select 2, id from roles where name='ROLE_MODERATOR'");
        jdbc.execute("insert into user_roles select 3, id from roles where name='ROLE_USER'");
        jdbc.execute("insert into user_filiais values (2,1),(3,1)");
    }

    String entrar(String login) throws Exception {
        String corpo = chamar(null, HttpMethod.POST, "/sessoes", "{\"login\":\"%s\",\"senha\":\"%s\"}".formatted(login, SENHA))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(corpo).get("token").asString();
    }

    ResultActions chamar(String token, HttpMethod metodo, String rota, String corpo) throws Exception {
        var requisicao = request(metodo, "/api/v1" + rota);
        if (token != null) {
            requisicao.header("Authorization", "Bearer " + token);
        }
        if (corpo != null) {
            requisicao.contentType(MediaType.APPLICATION_JSON).content(corpo);
        }
        return mvc.perform(requisicao);
    }

    ResultActions consultar(String token, String rota) throws Exception {
        return chamar(token, HttpMethod.GET, rota, null);
    }

    ResultActions enviar(String token, String rota, String corpo) throws Exception {
        return chamar(token, HttpMethod.POST, rota, corpo);
    }

    int inteiro(String sql) {
        return jdbc.queryForObject(sql, Integer.class);
    }
}
