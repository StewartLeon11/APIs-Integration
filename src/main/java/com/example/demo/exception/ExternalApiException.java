package com.example.demo.exception;

/** Se lanza cuando una API externa (CoinGecko o Frankfurter) falla o no responde. */
public class ExternalApiException extends RuntimeException {

    public ExternalApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
