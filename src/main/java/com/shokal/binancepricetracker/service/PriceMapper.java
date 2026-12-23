package com.shokal.binancepricetracker.service;

import com.shokal.binancepricetracker.dto.BinancePriceResponse;
import com.shokal.binancepricetracker.dto.PagedPriceResponse;
import com.shokal.binancepricetracker.dto.PriceResponse;
import com.shokal.binancepricetracker.entity.Price;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class PriceMapper {
    @Value("${binance.api.symbol}")
    private String defaultSymbol;

    public Price mapToPrice(BinancePriceResponse response) {
        Price price = new Price();
        price.setSymbol(defaultSymbol);
        price.setPrice(response.price());
        price.setFetchedAt(OffsetDateTime.now(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.SECONDS));
        price.setCloseTime(response.closeTime());
        return price;
    }

    public PriceResponse mapToPriceResponse(Price price) {
        return new PriceResponse(
                price.getSymbol(),
                price.getPrice(),
                price.getFetchedAt()
        );
    }

    public PagedPriceResponse mapToPagedPriceResponse(
            Page<Price> pricePage,
            List<PriceResponse> items
    ) {
        return new PagedPriceResponse(
                items,
                pricePage.getNumber(),
                pricePage.getSize(),
                pricePage.getTotalElements(),
                pricePage.hasNext()
        );
    }
}
