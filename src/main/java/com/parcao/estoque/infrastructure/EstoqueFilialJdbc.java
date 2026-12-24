package com.parcao.estoque.infrastructure;

import com.parcao.estoque.domain.EstoqueFilial;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.OptionalInt;

@Repository
class EstoqueFilialJdbc implements EstoqueFilial {

    private final JdbcClient jdbc;

    EstoqueFilialJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Posicao> listar(Long filialId) {
        return jdbc.sql("""
                        select e.produto_id, p.descricao_produto as descricao, e.quantidade
                        from estoque_filial e join produto p on p.id = e.produto_id
                        where e.filial_id = ? order by p.descricao_produto""")
                .param(filialId).query(Posicao.class).list();
    }

    @Override
    public void adicionar(Long filialId, Long produtoId, int quantidade) {
        jdbc.sql("""
                        insert into estoque_filial (filial_id, produto_id, quantidade) values (?, ?, ?)
                        on conflict (filial_id, produto_id)
                        do update set quantidade = estoque_filial.quantidade + excluded.quantidade""")
                .params(filialId, produtoId, quantidade).update();
    }

    @Override
    public OptionalInt baixar(Long filialId, Long produtoId, int quantidade) {
        return jdbc.sql("""
                        update estoque_filial set quantidade = quantidade - :quantidade
                        where filial_id = :filial and produto_id = :produto and quantidade >= :quantidade
                        returning quantidade""")
                .param("quantidade", quantidade).param("filial", filialId).param("produto", produtoId)
                .query(Integer.class).optional()
                .map(OptionalInt::of).orElseGet(OptionalInt::empty);
    }
}
