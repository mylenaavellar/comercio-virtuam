package com.exemplo.comercio_virtuam.service;

import com.exemplo.comercio_virtuam.exception.DadosInvalidosException;
import com.exemplo.comercio_virtuam.exception.ProdutoExistenteException;
import com.exemplo.comercio_virtuam.exception.ProdutoNaoEncontradoException;
import com.exemplo.comercio_virtuam.model.Produto;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class LojaService {
    
    private final Map<Integer, Produto> produtos = new HashMap<>();

    public Produto cadastrarProduto(Integer codigo, BigDecimal preco) {
        // Valida campos obrigatorios ausentes ou valores invalidos (400 Bad Request)
        if (codigo == null || preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DadosInvalidosException("Codigo e preco sao obrigatorios e o preco deve ser maior que zero.");
        }
        // Valida se ja existe produto com o mesmo codigo (409 Conflict)
        if (produtos.containsKey(codigo)) {
            throw new ProdutoExistenteException("Ja existe um produto com o codigo: " + codigo);
        }
        // Cria o produto com estoque inicial igual a 0
        Produto novoProduto = new Produto(codigo, preco);
        produtos.put(codigo, novoProduto);
        return novoProduto;
    }

    public Integer consultarEstoque(Integer codigo) {
        if (codigo == null) {
            throw new DadosInvalidosException("O codigo do produto e obrigatorio.");
        }
        Produto produto = produtos.get(codigo);
        if (produto == null) {
            throw new ProdutoNaoEncontradoException("Produto nao encontrado com o codigo: " + codigo);
        }
        return produto.getEstoque();
    }

     public Produto entradaEstoque(Integer codigo, Integer quantidade) {
        if (codigo == null || quantidade == null || quantidade <= 0) {
            throw new DadosInvalidosException("Codigo e quantidade sao obrigatorios e a quantidade deve ser maior que zero.");
        }
        Produto produto = produtos.get(codigo);
        if (produto == null) {
            throw new ProdutoNaoEncontradoException("Produto nao encontrado com o codigo: " + codigo);
        }
        produto.setEstoque(produto.getEstoque() + quantidade);
        return produto;
    }

    public Produto saidaEstoque(Integer codigo, Integer quantidade) {
        if (codigo == null || quantidade == null || quantidade <= 0) {
            throw new DadosInvalidosException("Codigo e quantidade sao obrigatorios e a quantidade deve ser maior que zero.");
        }
        Produto produto = produtos.get(codigo);
        if (produto == null) {
            throw new ProdutoNaoEncontradoException("Produto nao encontrado com o codigo: " + codigo);
        }
        if (produto.getEstoque() < quantidade) {
            throw new DadosInvalidosException("Estoque insuficiente para o produto: " + codigo);
        }
        produto.setEstoque(produto.getEstoque() - quantidade);
        return produto;
    }
}