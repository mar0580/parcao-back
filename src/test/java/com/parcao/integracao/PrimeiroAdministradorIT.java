package com.parcao.integracao;

import com.parcao.identidade.application.CadastroUsuarios;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class PrimeiroAdministradorIT extends TesteDeIntegracao {

    @Autowired CadastroUsuarios usuarios;

    @Test
    void criaAdministradorQueConsegueEntrarSoEmBancoSemUsuarios() throws Exception {
        assertThat(usuarios.criarPrimeiroAdministrador("dono", "dono@parcao.com", SENHA)).isFalse();

        jdbc.execute("truncate users restart identity cascade");
        assertThat(usuarios.criarPrimeiroAdministrador("dono", "dono@parcao.com", SENHA)).isTrue();

        consultar(entrar("dono"), "/usuarios")
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk());
    }
}
