package com.parcao.catalogo.application;

import com.parcao.catalogo.domain.FormaPagamento;
import com.parcao.catalogo.domain.FormasPagamento;
import com.parcao.shared.domain.NaoEncontradoException;
import com.parcao.shared.domain.RegraVioladaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class CadastroFormasPagamento {

    private final FormasPagamento formas;

    public CadastroFormasPagamento(FormasPagamento formas) {
        this.formas = formas;
    }

    @Transactional(readOnly = true)
    public List<FormaPagamento> listar() {
        return formas.listar();
    }

    @Transactional(readOnly = true)
    public FormaPagamento buscar(Long id) {
        return formas.buscar(id).orElseThrow(() -> new NaoEncontradoException("Forma de pagamento não encontrada"));
    }

    public FormaPagamento criar(FormaPagamento nova) {
        exigirNomeLivre(nova);
        return formas.salvar(nova);
    }

    public FormaPagamento alterar(FormaPagamento alterada) {
        buscar(alterada.id());
        exigirNomeLivre(alterada);
        return formas.salvar(alterada);
    }

    public void excluir(Long id) {
        buscar(id);
        formas.excluir(id);
    }

    private void exigirNomeLivre(FormaPagamento candidata) {
        formas.buscarPorNome(candidata.nome())
                .filter(outra -> !Objects.equals(outra.id(), candidata.id()))
                .ifPresent(outra -> {
                    throw new RegraVioladaException("Já existe uma forma de pagamento com esse nome");
                });
    }
}
