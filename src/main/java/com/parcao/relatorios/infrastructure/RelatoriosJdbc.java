package com.parcao.relatorios.infrastructure;

import com.parcao.relatorios.application.Relatorios;
import com.parcao.shared.domain.Periodo;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional(readOnly = true)
class RelatoriosJdbc implements Relatorios {

    private final JdbcClient jdbc;

    RelatoriosJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<VendaPorPagamento> vendasPorPagamento(Long filialId, Periodo periodo) {
        return consultar("""
                select t.nome_taxa as forma_pagamento, count(*) as quantidade, sum(p.valor_total) as total
                from pedido p join taxa_venda t on t.id = p.taxa_venda_id
                where p.filial_id = :filial and p.date_pedido >= :inicio and p.date_pedido < :fim
                group by t.nome_taxa order by t.nome_taxa""", filialId, periodo, VendaPorPagamento.class);
    }

    @Override
    public List<Total> vendas(Long filialId, Periodo periodo, AgrupamentoTempo por) {
        String formato = switch (por) {
            case DIA -> "YYYY-MM-DD";
            case MES -> "YYYY-MM";
        };
        return consultar("""
                select to_char(p.date_pedido, '%s') as chave, sum(p.valor_total) as total
                from pedido p
                where p.filial_id = :filial and p.date_pedido >= :inicio and p.date_pedido < :fim
                group by 1 order by 1""".formatted(formato), filialId, periodo, Total.class);
    }

    @Override
    public List<Quantidade> perdasPorMes(Long filialId, Periodo periodo) {
        return consultar("""
                select to_char(f.date_fechamento_caixa, 'YYYY-MM') as chave, sum(i.perda) as quantidade
                from fechamento_caixa f join fechamento_caixa_itens i on i.fechamento_caixa_id = f.id
                where f.filial_id = :filial and f.date_fechamento_caixa >= :inicio and f.date_fechamento_caixa < :fim
                group by 1 order by 1""", filialId, periodo, Quantidade.class);
    }

    @Override
    public List<Quantidade> perdasPorProduto(Long filialId, Periodo periodo) {
        return consultar("""
                select p.descricao_produto as chave, sum(i.perda) as quantidade
                from fechamento_caixa f join fechamento_caixa_itens i on i.fechamento_caixa_id = f.id
                join produto p on p.id = i.produto_id
                where f.filial_id = :filial and f.date_fechamento_caixa >= :inicio and f.date_fechamento_caixa < :fim
                group by p.id, p.descricao_produto order by 1""", filialId, periodo, Quantidade.class);
    }

    private <T> List<T> consultar(String sql, Long filialId, Periodo periodo, Class<T> tipo) {
        return jdbc.sql(sql).param("filial", filialId)
                .param("inicio", periodo.inicio()).param("fim", periodo.fimExclusivo())
                .query(tipo).list();
    }
}
