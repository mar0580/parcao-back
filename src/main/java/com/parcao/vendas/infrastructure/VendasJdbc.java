package com.parcao.vendas.infrastructure;

import com.parcao.vendas.domain.Venda;
import com.parcao.vendas.domain.Vendas;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class VendasJdbc implements Vendas {

    private final JdbcClient jdbc;

    VendasJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long registrar(Venda venda) {
        Long id = jdbc.sql("""
                        insert into pedido (filial_id, user_id, cliente_id, taxa_venda_id, valor_total, custo_total, date_pedido, date_atualizacao)
                        values (?, ?, ?, ?, ?, ?, localtimestamp, localtimestamp) returning id""")
                .param(venda.filialId()).param(venda.usuarioId()).param(venda.clienteId()).param(venda.formaPagamentoId())
                .param(venda.total().valor()).param(venda.custo().valor())
                .query(Long.class).single();
        venda.itens().forEach(item -> jdbc.sql("""
                        insert into pedido_itens (pedido_id, produto_id, nome_produto, quantidade, valor_unitario, valor_total, custo_total)
                        values (?, ?, ?, ?, ?, ?, ?)""")
                .params(id, item.produtoId(), item.descricao(), item.quantidade(), item.preco().valor(),
                        item.total().valor(), item.custoTotal().valor())
                .update());
        return id;
    }
}
