package com.exemplo.comercio_virtuam.model;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Produto {

    private Integer codigo;
    private BigDecimal preco;
    private Integer estoque;
    private TipoProduto tipo;

    public Produto(Integer codigo, BigDecimal preco) {
        this(codigo, preco, 0, TipoProduto.NORMAL);
    }

    public Produto(Integer codigo, BigDecimal preco, TipoProduto tipo) {
        this(codigo, preco, 0, tipo);
    }

    public Produto(Integer codigo, BigDecimal preco, Integer estoque, TipoProduto tipo) {
        this.codigo = codigo;
        this.preco = preco;
        this.estoque = (estoque != null) ? estoque : 0;
        this.tipo = (tipo != null) ? tipo : TipoProduto.NORMAL;
    }
}