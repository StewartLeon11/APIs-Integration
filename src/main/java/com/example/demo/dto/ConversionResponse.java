package com.example.demo.dto;

import java.math.BigDecimal;

/** Resultado de convertir una cantidad de criptomoneda a una moneda fiat. */
public record ConversionResponse(
        String coin,
        BigDecimal amount,
        String currency,
        BigDecimal unitPrice,
        BigDecimal total) {
}
