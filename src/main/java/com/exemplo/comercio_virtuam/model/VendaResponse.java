package com.exemplo.comercio_virtuam.model;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VendaResponse {
    private BigDecimal total;
    private List<ItemVendaResponse> itens;
}