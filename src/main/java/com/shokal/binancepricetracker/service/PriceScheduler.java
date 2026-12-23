package com.shokal.binancepricetracker.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class PriceScheduler {
    private final PriceService priceService;

    @Scheduled(fixedDelayString = "${binance.poll.interval}")
    public void save() {
        priceService.save();
    }
}
