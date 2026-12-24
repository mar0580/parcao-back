package com.parcao.catalogo.application;

import com.parcao.catalogo.domain.Produto;
import com.parcao.catalogo.domain.Produtos;
import com.parcao.shared.domain.Dinheiro;
import com.parcao.shared.domain.NaoEncontradoException;
import com.parcao.shared.domain.RegraVioladaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class CadastroProdutos {

    private final Produtos produtos;

    public CadastroProdutos(Produtos produtos) {
        this.produtos = produtos;
    }

    @Transactional(readOnly = true)
    public List<Produto> listar() {
        return produtos.listar();
    }

    @Transactional(readOnly = true)
    public Produto buscar(Long id) {
        return produtos.buscar(id).orElseThrow(CadastroProdutos::naoEncontrado);
    }

    public Produto criar(String descricao, Dinheiro preco, Dinheiro custo, int estoque) {
        Produto produto = Produto.novo(descricao, preco, custo, estoque);
        exigirDescricaoLivre(produto);
        return produtos.salvar(produto);
    }

    public Produto alterar(Long id, String descricao, Dinheiro preco, Dinheiro custo) {
        Produto alterado = bloquear(id).alterar(descricao, preco, custo);
        exigirDescricaoLivre(alterado);
        return produtos.salvar(alterado);
    }

    public Produto registrarEntrada(Long id, int quantidade) {
        return produtos.salvar(bloquear(id).receber(quantidade));
    }

    public Produto retirarDoEstoqueGeral(Long id, int quantidade) {
        return produtos.salvar(bloquear(id).retirar(quantidade));
    }

    public void excluir(Long id) {
        buscar(id);
        produtos.excluir(id);
    }

    private Produto bloquear(Long id) {
        return produtos.buscarParaAtualizar(id).orElseThrow(CadastroProdutos::naoEncontrado);
    }

    private void exigirDescricaoLivre(Produto produto) {
        produtos.buscarPorDescricao(produto.descricao())
                .filter(outro -> !Objects.equals(outro.id(), produto.id()))
                .ifPresent(outro -> {
                    throw new RegraVioladaException("Já existe um produto com essa descrição");
                });
    }

    private static NaoEncontradoException naoEncontrado() {
        return new NaoEncontradoException("Produto não encontrado");
    }
}
