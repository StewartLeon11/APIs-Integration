package com.example.demo.web;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ConversionResponse;
import com.example.demo.dto.PriceResponse;
import com.example.demo.service.ConversionService;

@RestController
@RequestMapping("/api")
public class CryptoController {

    private final ConversionService conversionService;

    public CryptoController(ConversionService conversionService) {
        this.conversionService = conversionService;
    }

    @GetMapping("/crypto/{coinId}/price")
    public PriceResponse price(@PathVariable("coinId") String coinId,
                               @RequestParam(name = "currency", defaultValue = "USD") String currency) {
        return conversionService.getPrice(coinId, currency);
    }

    @GetMapping("/convert")
    public ConversionResponse convert(@RequestParam(name = "coin") String coin,
                                      @RequestParam(name = "amount") BigDecimal amount,
                                      @RequestParam(name = "to") String to) {
        return conversionService.convert(coin, amount, to);
    }

    @GetMapping("/currencies")
    public Map<String, String> currencies() {
        return conversionService.getCurrencies();
    }
}
