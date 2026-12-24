package com.parcao.catalogo.application;

import com.parcao.catalogo.domain.Filial;
import com.parcao.catalogo.domain.Filiais;
import com.parcao.shared.domain.NaoEncontradoException;
import com.parcao.shared.domain.RegraVioladaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class CadastroFiliais {

    private final Filiais filiais;

    public CadastroFiliais(Filiais filiais) {
        this.filiais = filiais;
    }

    @Transactional(readOnly = true)
    public List<Filial> listar() {
        return filiais.listar();
    }

    @Transactional(readOnly = true)
    public Filial buscar(Long id) {
        return filiais.buscar(id).orElseThrow(() -> new NaoEncontradoException("Filial não encontrada"));
    }

    public Filial criar(Filial nova) {
        exigirNomeLivre(nova);
        return filiais.salvar(nova);
    }

    public Filial alterar(Filial alterada) {
        buscar(alterada.id());
        exigirNomeLivre(alterada);
        return filiais.salvar(alterada);
    }

    public void excluir(Long id) {
        buscar(id);
        filiais.excluir(id);
    }

    private void exigirNomeLivre(Filial candidata) {
        filiais.buscarPorNome(candidata.nome())
                .filter(outra -> !Objects.equals(outra.id(), candidata.id()))
                .ifPresent(outra -> {
                    throw new RegraVioladaException("Já existe uma filial com esse nome");
                });
    }
}
