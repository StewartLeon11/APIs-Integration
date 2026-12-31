package com.example.demo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.demo.client.CoinGeckoClient;
import com.example.demo.client.FrankfurterClient;
import com.example.demo.dto.ConversionResponse;
import com.example.demo.dto.PriceResponse;
import com.example.demo.exception.NotFoundException;

@Service
public class ConversionService {

    private static final int SCALE = 8;

    private final CoinGeckoClient coinGeckoClient;
    private final FrankfurterClient frankfurterClient;

    public ConversionService(CoinGeckoClient coinGeckoClient, FrankfurterClient frankfurterClient) {
        this.coinGeckoClient = coinGeckoClient;
        this.frankfurterClient = frankfurterClient;
    }

    /** Precio de 1 unidad de la cripto en la moneda indicada. */
    public PriceResponse getPrice(String coinId, String currency) {
        String coin = normalizeCoin(coinId);
        String fiat = normalizeCurrency(currency);

        BigDecimal unitPrice = unitPrice(coin, fiat);
        return new PriceResponse(coin, fiat, unitPrice);
    }

    /** Valor de {@code amount} unidades de la cripto expresado en la moneda indicada. */
    public ConversionResponse convert(String coinId, BigDecimal amount, String currency) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("El parámetro 'amount' debe ser mayor que 0");
        }
        String coin = normalizeCoin(coinId);
        String fiat = normalizeCurrency(currency);

        BigDecimal unitPrice = unitPrice(coin, fiat);
        BigDecimal total = unitPrice.multiply(amount).setScale(SCALE, RoundingMode.HALF_UP);
        return new ConversionResponse(coin, amount, fiat, unitPrice, total);
    }

    /** Catálogo de monedas fiat soportadas (código -> nombre). */
    public Map<String, String> getCurrencies() {
        return frankfurterClient.getCurrencies();
    }

    /**
     * precio_en_X = precio_USD (CoinGecko) × tasa USD→X (Frankfurter)
     */
    private BigDecimal unitPrice(String coin, String fiat) {
        BigDecimal usdPrice = coinGeckoClient.getUsdPrice(coin);
        if (usdPrice == null) {
            throw new NotFoundException("Criptomoneda no encontrada: " + coin);
        }
        BigDecimal usdRate = frankfurterClient.getUsdRate(fiat);
        return usdPrice.multiply(usdRate).setScale(SCALE, RoundingMode.HALF_UP);
    }

    private String normalizeCoin(String coinId) {
        if (coinId == null || coinId.isBlank()) {
            throw new IllegalArgumentException("El id de la criptomoneda es obligatorio");
        }
        return coinId.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("La moneda es obligatoria");
        }
        return currency.trim().toUpperCase(Locale.ROOT);
    }
}
