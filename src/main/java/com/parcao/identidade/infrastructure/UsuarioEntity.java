package com.parcao.identidade.infrastructure;

import com.parcao.identidade.domain.Perfil;
import com.parcao.identidade.domain.Usuario;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
class UsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String userName;
    String nomeCompleto;
    String email;
    String password;
    @CreationTimestamp
    LocalDateTime dateInsert;
    @UpdateTimestamp
    LocalDateTime dateAtualizacao;
    @ManyToMany
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    Set<PapelEntity> papeis = new HashSet<>();
    @ElementCollection
    @CollectionTable(name = "user_filiais", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "filial_id")
    Set<Long> filiais = new HashSet<>();

    void copiar(Usuario usuario, Set<PapelEntity> novosPapeis) {
        userName = usuario.login();
        nomeCompleto = usuario.nome();
        email = usuario.email();
        password = usuario.senhaCodificada();
        papeis.retainAll(novosPapeis);
        papeis.addAll(novosPapeis);
        filiais.retainAll(usuario.filiais());
        filiais.addAll(usuario.filiais());
    }

    Usuario paraDominio() {
        Set<Perfil> perfis = papeis.stream().map(PapelEntity::perfil).collect(Collectors.toSet());
        return new Usuario(id, userName, nomeCompleto, email, password, perfis, filiais);
    }
}
