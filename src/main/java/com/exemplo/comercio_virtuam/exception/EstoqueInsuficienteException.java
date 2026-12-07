package com.exemplo.comercio_virtuam.exception;

public class EstoqueInsuficienteException extends RuntimeException {
    public EstoqueInsuficienteException(Integer codigo) {
        super("Estoque insuficiente para o produto " + codigo);
    }
}