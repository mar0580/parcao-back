package com.parcao.vendas.application;

import com.parcao.catalogo.application.CadastroFiliais;
import com.parcao.catalogo.application.CadastroFormasPagamento;
import com.parcao.catalogo.application.CadastroProdutos;
import com.parcao.catalogo.domain.FormaPagamento;
import com.parcao.catalogo.domain.Produto;
import com.parcao.estoque.application.BaixarEstoque;
import com.parcao.estoque.application.ItemSolicitado;
import com.parcao.shared.domain.DadoInvalidoException;
import com.parcao.shared.domain.Dinheiro;
import com.parcao.vendas.domain.Cliente;
import com.parcao.vendas.domain.Clientes;
import com.parcao.vendas.domain.Venda;
import com.parcao.vendas.domain.Vendas;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Saldo, estoque e pedido mudam juntos ou não mudam. */
@Service
public class RegistrarVenda {

    private final CadastroFiliais filiais;
    private final CadastroProdutos produtos;
    private final CadastroFormasPagamento formasPagamento;
    private final Clientes clientes;
    private final BaixarEstoque baixarEstoque;
    private final Vendas vendas;

    public RegistrarVenda(CadastroFiliais filiais, CadastroProdutos produtos, CadastroFormasPagamento formasPagamento,
                          Clientes clientes, BaixarEstoque baixarEstoque, Vendas vendas) {
        this.filiais = filiais;
        this.produtos = produtos;
        this.formasPagamento = formasPagamento;
        this.clientes = clientes;
        this.baixarEstoque = baixarEstoque;
        this.vendas = vendas;
    }

    @Transactional
    public Recibo executar(Pedido pedido) {
        filiais.buscar(pedido.filialId());
        FormaPagamento forma = formasPagamento.buscar(pedido.formaPagamentoId());
        List<Venda.Item> itens = ItemSolicitado.agrupar(pedido.itens()).stream().map(this::precificar).toList();
        Venda venda = new Venda(pedido.filialId(), pedido.usuarioId(), pedido.clienteId(), forma.id(), itens);

        if (forma.usaSaldo()) {
            debitarSaldo(venda);
        }
        venda.itens().forEach(i -> baixarEstoque.executar(venda.filialId(), i.produtoId(), i.descricao(), i.quantidade()));
        return new Recibo(vendas.registrar(venda), venda.total());
    }

    private Venda.Item precificar(ItemSolicitado item) {
        Produto produto = produtos.buscar(item.produtoId());
        return new Venda.Item(produto.id(), produto.descricao(), item.quantidade(), produto.preco(), produto.custo());
    }

    private void debitarSaldo(Venda venda) {
        if (venda.clienteId() == null) {
            throw new DadoInvalidoException("Escolha o cliente para pagar com saldo");
        }
        Cliente cliente = clientes.buscarParaAtualizar(venda.clienteId()).orElseThrow(CadastroClientes::naoEncontrado);
        clientes.salvar(cliente.debitar(venda.total()));
    }

    public record Pedido(Long filialId, Long usuarioId, Long clienteId, Long formaPagamentoId, List<ItemSolicitado> itens) {
    }

    public record Recibo(Long id, Dinheiro total) {
    }
}
