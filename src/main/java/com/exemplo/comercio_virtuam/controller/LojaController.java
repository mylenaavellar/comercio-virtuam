package com.exemplo.comercio_virtuam.controller;

import com.exemplo.comercio_virtuam.model.Produto;
import com.exemplo.comercio_virtuam.model.QuantidadeRequest;
import com.exemplo.comercio_virtuam.model.VendaRequest;
import com.exemplo.comercio_virtuam.model.VendaResponse;
import com.exemplo.comercio_virtuam.service.LojaService;
import com.exemplo.comercio_virtuam.model.EstoqueResponse;
import com.exemplo.comercio_virtuam.model.ProdutoImportado;
import com.exemplo.comercio_virtuam.model.ReajusteRequest;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/loja")
public class LojaController {

    private final LojaService lojaService;

    public LojaController(LojaService lojaService) {
        this.lojaService = lojaService;
    }

    @PostMapping("/produto")
    public ResponseEntity<Produto> cadastrarProduto(@RequestBody Produto requisicao) {
        Produto produtoCriado = lojaService.cadastrarProduto(
                requisicao.getCodigo(),
                requisicao.getPreco(),
                requisicao.getTipo(),
                requisicao.getEstoque()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoCriado);
    }

    @GetMapping("/produto/{codigo}/estoque")
    public ResponseEntity<EstoqueResponse> consultarEstoque(@PathVariable Integer codigo) {
        Integer estoque = lojaService.consultarEstoque(codigo);
        return ResponseEntity.ok(new EstoqueResponse(codigo, estoque));
    }

    @PutMapping("/produto/{codigo}/entrada")
    public ResponseEntity<EstoqueResponse> entradaEstoque(
            @PathVariable Integer codigo,
            @RequestBody QuantidadeRequest requisicao) {
        Produto produto = lojaService.entradaEstoque(codigo, requisicao.getQuantidade());
        return ResponseEntity.ok(new EstoqueResponse(produto.getCodigo(), produto.getEstoque()));
    }

    @PutMapping("/produto/{codigo}/saida")
    public ResponseEntity<EstoqueResponse> saidaEstoque(
            @PathVariable Integer codigo,
            @RequestBody QuantidadeRequest requisicao) {
        Produto produto = lojaService.saidaEstoque(codigo, requisicao.getQuantidade());
        return ResponseEntity.ok(new EstoqueResponse(produto.getCodigo(), produto.getEstoque()));
    }

    @PostMapping("/venda")
    public ResponseEntity<VendaResponse> realizarVenda(@RequestBody(required = false) VendaRequest requisicao) {
        VendaResponse resposta = lojaService.realizarVenda(requisicao != null ? requisicao.getItens() : null);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @PutMapping("/produto/reajuste")
    public ResponseEntity<List<ProdutoImportado>> reajustarImportados(
            @RequestBody(required = false) ReajusteRequest requisicao) {
        List<ProdutoImportado> atualizados = lojaService.reajustarPrecosImportados(
                requisicao != null ? requisicao.getTaxa() : null
        );
        return ResponseEntity.ok(atualizados);
    }
}