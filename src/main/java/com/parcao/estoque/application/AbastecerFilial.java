package com.parcao.estoque.application;

import com.parcao.catalogo.application.CadastroFiliais;
import com.parcao.catalogo.application.CadastroProdutos;
import com.parcao.catalogo.domain.Produto;
import com.parcao.estoque.domain.Abastecimento;
import com.parcao.estoque.domain.Abastecimentos;
import com.parcao.estoque.domain.EstoqueFilial;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AbastecerFilial {

    private final CadastroFiliais filiais;
    private final CadastroProdutos produtos;
    private final Abastecimentos abastecimentos;
    private final EstoqueFilial estoque;

    public AbastecerFilial(CadastroFiliais filiais, CadastroProdutos produtos, Abastecimentos abastecimentos, EstoqueFilial estoque) {
        this.filiais = filiais;
        this.produtos = produtos;
        this.abastecimentos = abastecimentos;
        this.estoque = estoque;
    }

    public Long executar(Long filialId, Long usuarioId, List<ItemSolicitado> solicitados) {
        filiais.buscar(filialId);
        List<Abastecimento.Item> itens = ItemSolicitado.agrupar(solicitados).stream()
                .map(item -> transferir(filialId, item))
                .toList();
        return abastecimentos.registrar(new Abastecimento(null, filialId, usuarioId, itens));
    }

    private Abastecimento.Item transferir(Long filialId, ItemSolicitado item) {
        Produto produto = produtos.retirarDoEstoqueGeral(item.produtoId(), item.quantidade());
        estoque.adicionar(filialId, item.produtoId(), item.quantidade());
        return new Abastecimento.Item(produto.id(), produto.descricao(), item.quantidade());
    }

    @Transactional(readOnly = true)
    public List<EstoqueFilial.Posicao> consultar(Long filialId) {
        return estoque.listar(filialId);
    }
}
