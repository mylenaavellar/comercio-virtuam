package com.exemplo.comercio_virtuam.controller;

import com.exemplo.comercio_virtuam.model.Produto;
import com.exemplo.comercio_virtuam.service.LojaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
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
        Produto produtoCriado = lojaService.cadastrarProduto(requisicao.getCodigo(), requisicao.getPreco());
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoCriado);
    }
}