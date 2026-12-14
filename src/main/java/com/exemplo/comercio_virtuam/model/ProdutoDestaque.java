package com.exemplo.comercio_virtuam.model;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProdutoDestaque extends Produto {

    private Integer pontuacao;

    public ProdutoDestaque() {
        super();
        this.setTipo(TipoProduto.DESTAQUE);
        this.pontuacao = 10;
    }

    public ProdutoDestaque(Integer codigo, BigDecimal preco) {
        super(codigo, preco, TipoProduto.DESTAQUE);
        this.pontuacao = 10;
    }

    public ProdutoDestaque(Integer codigo, BigDecimal preco, Integer estoque) {
        super(codigo, preco, estoque, TipoProduto.DESTAQUE);
        this.pontuacao = 10;
    }

    public void adicionarPontuacaoVenda(int quantidadeVendida) {
        if (quantidadeVendida > 0) {
            this.pontuacao += quantidadeVendida / 10;
        }
    }
}