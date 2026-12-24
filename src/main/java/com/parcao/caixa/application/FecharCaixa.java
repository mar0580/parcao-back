package com.parcao.caixa.application;

import com.parcao.caixa.domain.ControleDiario;
import com.parcao.caixa.domain.Fechamento;
import com.parcao.caixa.domain.Fechamentos;
import com.parcao.catalogo.application.CadastroFiliais;
import com.parcao.catalogo.application.CadastroProdutos;
import com.parcao.shared.domain.Periodo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FecharCaixa {

    private final Fechamentos fechamentos;
    private final CadastroFiliais filiais;
    private final CadastroProdutos produtos;

    public FecharCaixa(Fechamentos fechamentos, CadastroFiliais filiais, CadastroProdutos produtos) {
        this.fechamentos = fechamentos;
        this.filiais = filiais;
        this.produtos = produtos;
    }

    @Transactional
    public Long executar(Fechamento fechamento) {
        filiais.buscar(fechamento.filialId());
        fechamento.contagens().forEach(c -> produtos.buscar(c.produtoId()));
        return fechamentos.registrar(fechamento);
    }

    @Transactional(readOnly = true)
    public ControleDiario consultar(Long filialId, Long produtoId, Periodo periodo) {
        return ControleDiario.de(produtoId, fechamentos.resumir(filialId, periodo),
                fechamentos.observacoes(filialId, produtoId, periodo));
    }
}
