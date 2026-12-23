package com.shokal.binancepricetracker.client;

import com.shokal.binancepricetracker.dto.BinancePriceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class BinanceClient {
    private static final String SYMBOL_PARAM = "symbol";

    private final RestClient restClient;

    @Value("${binance.api.symbol}")
    private String symbol;

    @Value("${binance.api.avg-price-path}")
    private String avgPricePath;

    @Retryable(
            includes = {ResourceAccessException.class, HttpServerErrorException.class},
            maxRetries = 4,
            delayString = "500ms",
            multiplier = 1.5,
            maxDelay = 3000
    )
    public BinancePriceResponse getCurrentPrice() {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(avgPricePath)
                        .queryParam(SYMBOL_PARAM, symbol)
                        .build())
                .retrieve()
                .body(BinancePriceResponse.class);
    }
}
