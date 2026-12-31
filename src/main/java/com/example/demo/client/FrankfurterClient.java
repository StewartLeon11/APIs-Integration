package com.example.demo.client;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.example.demo.exception.ExternalApiException;
import com.example.demo.exception.NotFoundException;

@Component
public class FrankfurterClient {

    private final RestClient restClient;

    public FrankfurterClient(@Qualifier("frankfurterRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Devuelve cuántas unidades de {@code currency} equivalen a 1 USD.
     * Lanza {@link NotFoundException} si la moneda no está soportada.
     * Cacheado 5 minutos. Las excepciones no se cachean.
     */
    @Cacheable(cacheNames = "frankfurter-usd-rate", key = "#currency")
    public BigDecimal getUsdRate(String currency) {
        if ("USD".equals(currency)) {
            return BigDecimal.ONE;
        }

        LatestRates latest;
        try {
            latest = restClient.get()
                    .uri(uri -> uri.path("/latest")
                            .queryParam("base", "USD")
                            .queryParam("symbols", currency)
                            .build())
                    .retrieve()
                    .body(LatestRates.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().is4xxClientError() && e.getStatusCode().value() != 429) {
                throw new NotFoundException("Moneda no soportada: " + currency);
            }
            throw new ExternalApiException("Error consultando Frankfurter: " + e.getMessage(), e);
        } catch (RestClientException e) {
            throw new ExternalApiException("No se pudo consultar Frankfurter: " + e.getMessage(), e);
        }

        if (latest == null || latest.rates() == null || !latest.rates().containsKey(currency)) {
            throw new NotFoundException("Moneda no soportada: " + currency);
        }
        return latest.rates().get(currency);
    }

    /**
     * Devuelve el catálogo de monedas (código -> nombre). Cacheado 5 minutos.
     */
    @Cacheable(cacheNames = "frankfurter-currencies")
    public Map<String, String> getCurrencies() {
        Map<String, String> currencies;
        try {
            currencies = restClient.get()
                    .uri("/currencies")
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, String>>() {});
        } catch (RestClientException e) {
            throw new ExternalApiException("No se pudo consultar Frankfurter: " + e.getMessage(), e);
        }
        return currencies == null ? Map.of() : currencies;
    }

    /** Respuesta de {@code GET /latest}. */
    public record LatestRates(BigDecimal amount, String base, LocalDate date, Map<String, BigDecimal> rates) {
    }
}
