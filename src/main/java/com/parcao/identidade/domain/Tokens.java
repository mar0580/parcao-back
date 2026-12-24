package com.parcao.identidade.domain;

import java.util.Optional;

public interface Tokens {

    String emitir(Usuario usuario);

    /** Id do usuário, ou vazio se o token não for válido. */
    Optional<Long> ler(String token);
}
