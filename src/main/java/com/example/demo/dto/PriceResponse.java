package com.example.demo.dto;

import java.math.BigDecimal;

/** Precio de 1 unidad de la criptomoneda en la moneda indicada. */
public record PriceResponse(String coin, String currency, BigDecimal price) {
}
