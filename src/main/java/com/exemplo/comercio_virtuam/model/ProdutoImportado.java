package com.exemplo.comercio_virtuam.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ProdutoImportado extends Produto {

    public ProdutoImportado() {
        super();
        this.setTipo(TipoProduto.IMPORTADO);
    }

    public ProdutoImportado(Integer codigo, BigDecimal preco) {
        super(codigo, preco, TipoProduto.IMPORTADO);
    }

    public ProdutoImportado(Integer codigo, BigDecimal preco, Integer estoque) {
        super(codigo, preco, estoque, TipoProduto.IMPORTADO);
    }

    public void reajustarPreco(BigDecimal taxaPercentual) {
        BigDecimal fator = BigDecimal.ONE.add(
                taxaPercentual.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP)
        );
        BigDecimal novoPreco = this.getPreco().multiply(fator).setScale(2, RoundingMode.HALF_UP);
        this.setPreco(novoPreco);
    }
}