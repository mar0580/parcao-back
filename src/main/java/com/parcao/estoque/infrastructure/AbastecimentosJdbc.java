package com.parcao.estoque.infrastructure;

import com.parcao.estoque.domain.Abastecimento;
import com.parcao.estoque.domain.Abastecimentos;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class AbastecimentosJdbc implements Abastecimentos {

    private final JdbcClient jdbc;

    AbastecimentosJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long registrar(Abastecimento abastecimento) {
        Long id = jdbc.sql("""
                        insert into abastecimento (filial_id, user_id, date_abastecimento, date_atualizacao)
                        values (?, ?, localtimestamp, localtimestamp) returning id""")
                .params(abastecimento.filialId(), abastecimento.usuarioId()).query(Long.class).single();
        abastecimento.itens().forEach(item -> jdbc.sql("""
                        insert into abastecimento_itens (abastecimento_id, produto_id, nome_produto, quantidade)
                        values (?, ?, ?, ?)""")
                .params(id, item.produtoId(), item.descricao(), item.quantidade()).update());
        return id;
    }
}
