package com.parcao.integracao;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IdentidadeECatalogoIT extends TesteDeIntegracao {

    private static final String NOVO_USUARIO = """
            {"login":"novo","nome":"Novo","email":"novo@parcao.com","senha":"senha123","perfis":["%s"],"filiais":[1]}""";

    @Test
    void entraComLoginOuEmailERecebePerfisEFiliais() throws Exception {
        for (String login : new String[]{"comum", "COMUM@parcao.com"}) {
            enviar(null, "/sessoes", "{\"login\":\"" + login + "\",\"senha\":\"senha123\"}").andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isNotEmpty())
                    .andExpect(jsonPath("$.usuario.perfis", contains("USER")))
                    .andExpect(jsonPath("$.usuario.filiais", contains(1)))
                    .andExpect(jsonPath("$.usuario.senha").doesNotExist());
        }
    }

    @Test
    void recusaSenhaErradaECorpoInvalido() throws Exception {
        enviar(null, "/sessoes", "{\"login\":\"comum\",\"senha\":\"errada\"}").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Usuário ou senha inválidos"));
        enviar(null, "/sessoes", "{}").andExpect(status().isBadRequest());
    }

    @Test
    void exigeTokenValido() throws Exception {
        consultar(null, "/produtos").andExpect(status().isUnauthorized()).andExpect(content().contentTypeCompatibleWith("application/problem+json"));
        consultar("qualquer.coisa.falsa", "/produtos").andExpect(status().isUnauthorized());
        consultar(entrar("comum"), "/produtos").andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void soAdminCadastraUsuarios() throws Exception {
        enviar(null, "/usuarios", NOVO_USUARIO.formatted("ADMIN")).andExpect(status().isUnauthorized());
        enviar(entrar("comum"), "/usuarios", NOVO_USUARIO.formatted("ADMIN")).andExpect(status().isForbidden());
        enviar(entrar("moderador"), "/usuarios", NOVO_USUARIO.formatted("USER")).andExpect(status().isForbidden());
        enviar(entrar("admin"), "/usuarios", NOVO_USUARIO.formatted("USER")).andExpect(status().isCreated());
        enviar(entrar("admin"), "/usuarios", NOVO_USUARIO.formatted("USER")).andExpect(status().isConflict());
        entrar("novo");
    }

    @Test
    void perdaDePerfilValeParaTokenJaEmitido() throws Exception {
        String admin = entrar("admin");
        jdbc.execute("update user_roles set role_id = (select id from roles where name='ROLE_USER') where user_id = 1");
        consultar(admin, "/usuarios").andExpect(status().isForbidden());
    }

    @Test
    void alteraEExcluiUsuarioMasNaoASiMesmo() throws Exception {
        String admin = entrar("admin");
        chamar(admin, HttpMethod.PUT, "/usuarios/3", """
                {"nome":"Outro","email":"outro@parcao.com","perfis":["MODERATOR"],"filiais":[1,2]}""")
                .andExpect(status().isOk()).andExpect(jsonPath("$.filiais", hasSize(2)));
        chamar(admin, HttpMethod.DELETE, "/usuarios/3", null).andExpect(status().isNoContent());
        chamar(admin, HttpMethod.DELETE, "/usuarios/1", null).andExpect(status().isConflict());
    }

    @Test
    void trocaAPropriaSenha() throws Exception {
        String comum = entrar("comum");
        chamar(comum, HttpMethod.PUT, "/usuarios/me/senha", "{\"atual\":\"errada\",\"nova\":\"outra123\"}").andExpect(status().isConflict());
        chamar(comum, HttpMethod.PUT, "/usuarios/me/senha", "{\"atual\":\"senha123\",\"nova\":\"outra123\"}").andExpect(status().isNoContent());
        enviar(null, "/sessoes", "{\"login\":\"comum\",\"senha\":\"outra123\"}").andExpect(status().isOk());
    }

    @Test
    void mantemProdutos() throws Exception {
        String admin = entrar("admin");
        String corpo = "{\"descricao\":\"Garrafa\",\"preco\":10,\"custo\":4,\"estoque\":3}";
        enviar(entrar("comum"), "/produtos", corpo).andExpect(status().isForbidden());
        enviar(admin, "/produtos", corpo).andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(3));
        enviar(admin, "/produtos", corpo.toLowerCase()).andExpect(status().isConflict());
        enviar(entrar("moderador"), "/produtos/3/entradas", "{\"quantidade\":7}").andExpect(jsonPath("$.estoque").value(10));
        chamar(admin, HttpMethod.PUT, "/produtos/3", "{\"descricao\":\"Garrafa 1L\",\"preco\":12,\"custo\":4}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.estoque").value(10)).andExpect(jsonPath("$.preco").value(12.0));
        chamar(admin, HttpMethod.DELETE, "/produtos/3", null).andExpect(status().isNoContent());
        chamar(admin, HttpMethod.DELETE, "/produtos/3", null).andExpect(status().isNotFound());
    }

    @Test
    void mantemFiliaisEFormasDePagamento() throws Exception {
        String admin = entrar("admin");
        enviar(admin, "/filiais", "{\"nome\":\"Norte\",\"descricao\":\"Zona norte\"}").andExpect(status().isCreated());
        chamar(admin, HttpMethod.PUT, "/filiais/3", "{\"nome\":\"Centro\",\"descricao\":\"x\"}").andExpect(status().isConflict());
        chamar(admin, HttpMethod.DELETE, "/filiais/3", null).andExpect(status().isNoContent());
        enviar(admin, "/formas-pagamento", "{\"nome\":\"Crédito\",\"valorTaxa\":0.5,\"percentualTaxa\":3.2,\"usaSaldo\":false}").andExpect(status().isCreated());
        enviar(admin, "/formas-pagamento", "{\"nome\":\"X\",\"valorTaxa\":0,\"percentualTaxa\":101}").andExpect(status().isBadRequest());
        chamar(admin, HttpMethod.PUT, "/formas-pagamento/4", "{\"nome\":\"Crédito\",\"valorTaxa\":0,\"percentualTaxa\":3,\"usaSaldo\":false}").andExpect(status().isOk());
        chamar(admin, HttpMethod.DELETE, "/formas-pagamento/4", null).andExpect(status().isNoContent());
        assertThat(inteiro("select count(*) from filial")).isEqualTo(2);
    }
}
