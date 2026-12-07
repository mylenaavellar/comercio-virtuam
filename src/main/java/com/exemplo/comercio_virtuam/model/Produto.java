package com.exemplo.comercio_virtuam.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Produto {

    private Integer codigo;
    private BigDecimal preco;
    private Integer estoque;
    private TipoProduto tipo;

    public Produto(Integer codigo, BigDecimal preco) {
        this(codigo, preco, TipoProduto.NORMAL);
    }

    public Produto(Integer codigo, BigDecimal preco, TipoProduto tipo) {
        this.codigo = codigo;
        this.preco = preco;
        this.estoque = 0;
        this.tipo = (tipo != null) ? tipo : TipoProduto.NORMAL;
    }
}