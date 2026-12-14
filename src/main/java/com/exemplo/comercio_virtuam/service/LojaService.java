package com.exemplo.comercio_virtuam.service;

import com.exemplo.comercio_virtuam.exception.DadosInvalidosException;
import com.exemplo.comercio_virtuam.exception.ProdutoExistenteException;
import com.exemplo.comercio_virtuam.exception.ProdutoNaoEncontradoException;
import com.exemplo.comercio_virtuam.model.ItemVendaRequest;
import com.exemplo.comercio_virtuam.model.ItemVendaResponse;
import com.exemplo.comercio_virtuam.model.Produto;
import com.exemplo.comercio_virtuam.model.VendaResponse;
import com.exemplo.comercio_virtuam.exception.EstoqueInsuficienteException;
import com.exemplo.comercio_virtuam.model.ProdutoDestaque;
import com.exemplo.comercio_virtuam.model.TipoProduto;
import com.exemplo.comercio_virtuam.model.ProdutoImportado;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class LojaService {
    
    private final Map<Integer, Produto> produtos = new HashMap<>();

    public Produto cadastrarProduto(Integer codigo, BigDecimal preco) {
        return cadastrarProduto(codigo, preco, TipoProduto.NORMAL, 0);
    }

    public Produto cadastrarProduto(Integer codigo, BigDecimal preco, TipoProduto tipo) {
        return cadastrarProduto(codigo, preco, tipo, 0);
    }

    public Produto cadastrarProduto(Integer codigo, BigDecimal preco, TipoProduto tipo, Integer estoque) {
        // Valida campos obrigatorios ausentes, preco negativo ou estoque inicial negativo (400 Bad Request)
        if (codigo == null || preco == null || preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new DadosInvalidosException("Codigo e preco sao obrigatorios e o preco deve ser maior ou igual a zero.");
        }
        if (estoque != null && estoque < 0) {
            throw new DadosInvalidosException("O estoque inicial nao pode ser negativo.");
        }
        // Valida se ja existe produto com o mesmo codigo (409 Conflict)
        if (produtos.containsKey(codigo)) {
            throw new ProdutoExistenteException("Ja existe um produto com o codigo: " + codigo);
        }

        int estoqueEfetivo = (estoque != null) ? estoque : 0;
        TipoProduto tipoEfetivo = (tipo != null) ? tipo : TipoProduto.NORMAL;

        Produto novoProduto;
        if (tipoEfetivo == TipoProduto.DESTAQUE) {
            novoProduto = new ProdutoDestaque(codigo, preco, estoqueEfetivo);
        } else if (tipoEfetivo == TipoProduto.IMPORTADO) {
            novoProduto = new ProdutoImportado(codigo, preco, estoqueEfetivo);
        } else {
            novoProduto = new Produto(codigo, preco, estoqueEfetivo, tipoEfetivo);
        }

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
            throw new EstoqueInsuficienteException(codigo);
        }
        produto.setEstoque(produto.getEstoque() - quantidade);
        return produto;
    }

    public VendaResponse realizarVenda(List<ItemVendaRequest> itens) {
        // 400 Bad Request: lista de itens ausente ou vazia
        if (itens == null || itens.isEmpty()) {
            throw new DadosInvalidosException("A lista de itens da venda nao pode ser vazia.");
        }

        // Fase 1: Validacao atomica (nenhum estoque e alterado aqui)
        Map<Integer, Integer> quantidadeReservada = validarEstoqueTotalPorProduto(itens);

        // Fase 2: Efetivacao da baixa no estoque e calculo dos valores
        BigDecimal totalVenda = BigDecimal.ZERO;
        List<ItemVendaResponse> itensResponse = new ArrayList<>();

        for (ItemVendaRequest item : itens) {
            Produto produto = produtos.get(item.getCodigo());
            produto.setEstoque(produto.getEstoque() - item.getQuantidade());

            BigDecimal subtotal = produto.getPreco().multiply(BigDecimal.valueOf(item.getQuantidade()));
            totalVenda = totalVenda.add(subtotal);

            itensResponse.add(new ItemVendaResponse(
                    produto.getCodigo(),
                    item.getQuantidade(),
                    subtotal,
                    produto.getEstoque()
            ));
        }
        
        // Atualiza pontuacao de popularidade para produtos DESTAQUE (1 ponto a cada 10 unidades)
        for (Map.Entry<Integer, Integer> entry : quantidadeReservada.entrySet()) {
            Produto produto = produtos.get(entry.getKey());
            if (produto instanceof ProdutoDestaque produtoDestaque) {
                produtoDestaque.adicionarPontuacaoVenda(entry.getValue());
            }
        }
        
        return new VendaResponse(totalVenda, itensResponse);
    }

    private Map<Integer, Integer> validarEstoqueTotalPorProduto(List<ItemVendaRequest> itens) {
        Map<Integer, Integer> quantidadeTotalPorProduto = new HashMap<>();

        for (ItemVendaRequest item : itens) {
            if (item == null || item.getCodigo() == null || item.getQuantidade() == null || item.getQuantidade() <= 0) {
                throw new DadosInvalidosException("Cada item deve possuir codigo e quantidade valida maior que zero.");
            }
            if (!produtos.containsKey(item.getCodigo())) {
                throw new ProdutoNaoEncontradoException("Produto nao encontrado com o codigo: " + item.getCodigo());
            }
            quantidadeTotalPorProduto.merge(item.getCodigo(), item.getQuantidade(), Integer::sum);
        }

        for (Map.Entry<Integer, Integer> entry : quantidadeTotalPorProduto.entrySet()) {
            Integer codigo = entry.getKey();
            Integer totalSolicitado = entry.getValue();
            Produto produto = produtos.get(codigo);
            if (produto.getEstoque() < totalSolicitado) {
                throw new EstoqueInsuficienteException(codigo);
            }
        }

        return quantidadeTotalPorProduto;
    }
    public List<ProdutoImportado> reajustarPrecosImportados(BigDecimal taxa) {
    if (taxa == null) {
        throw new DadosInvalidosException("A taxa percentual de reajuste e obrigatoria.");
    }
    List<ProdutoImportado> importadosAtualizados = new ArrayList<>();
    for (Produto produto : produtos.values()) {
        if (produto instanceof ProdutoImportado produtoImportado) {
            produtoImportado.reajustarPreco(taxa);
            importadosAtualizados.add(produtoImportado);
        }
    }
    return importadosAtualizados;
 }
}