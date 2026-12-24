package com.parcao.identidade.infrastructure;

import com.parcao.identidade.domain.CodificadorSenha;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class CodificadorSenhaBCrypt implements CodificadorSenha {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String codificar(String senha) {
        return encoder.encode(senha);
    }

    @Override
    public boolean confere(String senha, String codificada) {
        return encoder.matches(senha, codificada);
    }
}
