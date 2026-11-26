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
public class ItemVendaResponse {
    private Integer codigo;
    private Integer quantidade;
    private BigDecimal subtotal;
    private Integer estoque;
}