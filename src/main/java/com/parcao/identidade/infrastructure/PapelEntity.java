package com.parcao.identidade.infrastructure;

import com.parcao.identidade.domain.Perfil;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "roles")
class PapelEntity {

    private static final String PREFIXO = "ROLE_";

    @Id
    Integer id;
    String name;

    static String nomeDe(Perfil perfil) {
        return PREFIXO + perfil.name();
    }

    Perfil perfil() {
        return Perfil.valueOf(name.substring(PREFIXO.length()));
    }
}
