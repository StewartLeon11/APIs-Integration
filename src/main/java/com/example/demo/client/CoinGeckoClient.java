package com.example.demo.client;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.example.demo.exception.ExternalApiException;

@Component
public class CoinGeckoClient {

    private final RestClient restClient;

    public CoinGeckoClient(@Qualifier("coingeckoRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Devuelve el precio de la criptomoneda en USD, o {@code null} si el id no existe.
     */
    public BigDecimal getUsdPrice(String coinId) {
        Map<String, Map<String, BigDecimal>> body;
        try {
            body = restClient.get()
                    .uri(uri -> uri.path("/simple/price")
                            .queryParam("ids", coinId)
                            .queryParam("vs_currencies", "usd")
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (RestClientException e) {
            throw new ExternalApiException("No se pudo consultar CoinGecko: " + e.getMessage(), e);
        }

        if (body == null) {
            return null;
        }
        Map<String, BigDecimal> prices = body.get(coinId);
        return prices == null ? null : prices.get("usd");
    }
}
