package com.exemplo.comercio_virtuam.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT) // Retorna 409
public class ProdutoExistenteException extends RuntimeException {
    public ProdutoExistenteException(String mensagem) {
        super(mensagem);
    }
}