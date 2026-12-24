package com.parcao.caixa.infrastructure;

import com.parcao.caixa.domain.Fechamento;
import com.parcao.caixa.domain.Fechamentos;
import com.parcao.caixa.domain.ResumoProduto;
import com.parcao.shared.domain.Periodo;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
class FechamentosJdbc implements Fechamentos {

    private final JdbcClient jdbc;

    FechamentosJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Long registrar(Fechamento fechamento) {
        Long id = jdbc.sql("""
                        insert into fechamento_caixa (filial_id, user_id, observacao, date_fechamento_caixa, date_atualizacao_fechamento_caixa)
                        values (?, ?, ?, localtimestamp, localtimestamp) returning id""")
                .param(fechamento.filialId()).param(fechamento.usuarioId()).param(fechamento.observacao())
                .query(Long.class).single();
        fechamento.contagens().forEach(c -> jdbc.sql("""
                        insert into fechamento_caixa_itens (fechamento_caixa_id, produto_id, inicio, entrada, perda, quantidade_final)
                        values (?, ?, ?, ?, ?, ?)""")
                .params(id, c.produtoId(), c.inicio(), c.entrada(), c.perda(), c.quantidadeFinal()).update());
        return id;
    }

    @Override
    public List<ResumoProduto> resumir(Long filialId, Periodo periodo) {
        return jdbc.sql("""
                        with contagem as (
                            select i.produto_id, count(*) as fechamentos, sum(i.inicio) as inicio, sum(i.entrada) as entrada,
                                   sum(i.perda) as perda, sum(i.quantidade_final) as quantidade_final
                            from fechamento_caixa f join fechamento_caixa_itens i on i.fechamento_caixa_id = f.id
                            where f.filial_id = :filial and f.date_fechamento_caixa >= :inicio and f.date_fechamento_caixa < :fim
                            group by i.produto_id
                        ), vendido as (
                            select i.produto_id, sum(i.quantidade) as quantidade, sum(i.valor_total) as valor, sum(i.custo_total) as custo
                            from pedido p join pedido_itens i on i.pedido_id = p.id
                            where p.filial_id = :filial and p.date_pedido >= :inicio and p.date_pedido < :fim
                            group by i.produto_id
                        )
                        select p.id as produto_id, p.descricao_produto as descricao,
                               p.valor_unitario as preco_cadastro, p.valor_custo_unitario as custo_cadastro,
                               coalesce(c.fechamentos, 0) as fechamentos, coalesce(c.inicio, 0) as inicio,
                               coalesce(c.entrada, 0) as entrada, coalesce(c.perda, 0) as perda,
                               coalesce(c.quantidade_final, 0) as quantidade_final,
                               coalesce(v.quantidade, 0) as quantidade_vendida,
                               coalesce(v.valor, 0) as valor_vendido, coalesce(v.custo, 0) as custo_vendido
                        from produto p
                        left join contagem c on c.produto_id = p.id
                        left join vendido v on v.produto_id = p.id
                        order by p.id""")
                .param("filial", filialId).param("inicio", periodo.inicio()).param("fim", periodo.fimExclusivo())
                .query(ResumoProduto.class).list();
    }

    @Override
    public List<String> observacoes(Long filialId, Long produtoId, Periodo periodo) {
        return jdbc.sql("""
                        select f.observacao from fechamento_caixa f
                        where f.filial_id = :filial and f.date_fechamento_caixa >= :inicio and f.date_fechamento_caixa < :fim
                          and f.observacao <> ''
                          and exists (select 1 from fechamento_caixa_itens i where i.fechamento_caixa_id = f.id and i.produto_id = :produto)
                        order by f.date_fechamento_caixa""")
                .param("filial", filialId).param("produto", produtoId)
                .param("inicio", periodo.inicio()).param("fim", periodo.fimExclusivo())
                .query(String.class).list();
    }
}
