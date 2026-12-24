package com.parcao.identidade.infrastructure;

import com.parcao.identidade.application.CadastroUsuarios;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
class PrimeiroAdministrador implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(PrimeiroAdministrador.class);

    private final CadastroUsuarios usuarios;
    private final String login;
    private final String email;
    private final String senha;

    PrimeiroAdministrador(CadastroUsuarios usuarios, @Value("${parcao.admin.login}") String login,
                          @Value("${parcao.admin.email}") String email, @Value("${parcao.admin.senha}") String senha) {
        this.usuarios = usuarios;
        this.login = login;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!senha.isBlank() && usuarios.criarPrimeiroAdministrador(login, email, senha)) {
            LOG.info("Primeiro administrador criado com o login {}", login);
        }
    }
}
