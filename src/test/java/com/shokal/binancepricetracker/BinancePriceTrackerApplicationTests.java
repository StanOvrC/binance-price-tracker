package com.shokal.binancepricetracker;

import com.shokal.binancepricetracker.client.BinanceClient;
import com.shokal.binancepricetracker.dto.AvgPriceResponse;
import com.shokal.binancepricetracker.dto.PagedPriceResponse;
import com.shokal.binancepricetracker.dto.PriceResponse;
import com.shokal.binancepricetracker.dto.TrendResponse;
import com.shokal.binancepricetracker.entity.Price;
import com.shokal.binancepricetracker.entity.Trend;
import com.shokal.binancepricetracker.repository.PriceRepository;
import com.shokal.binancepricetracker.service.PriceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class BinancePriceTrackerApplicationTests {
    @MockitoBean
    private BinanceClient binanceClient;
    @Autowired
    private PriceRepository priceRepository;
    @Autowired
    private PriceService priceService;

    @BeforeEach
    void setUp() {
        priceRepository.deleteAll();
    }

    @Test
    void shouldSaveAndCalculatePriceMetricsCorrectly() {
        Price p1 = new Price();
        p1.setPrice(BigDecimal.valueOf(400));
        p1.setSymbol("BNBUSDT");
        p1.setFetchedAt(OffsetDateTime.of(
                2026, 10, 30,
                10, 10, 10, 10,
                ZoneOffset.UTC
        ));
        p1.setCloseTime(1L);

        Price p2 = new Price();
        p2.setPrice(BigDecimal.valueOf(500));
        p2.setSymbol("BNBUSDT");
        p2.setFetchedAt(OffsetDateTime.of(
                2026, 10, 30,
                10, 20, 10, 10,
                ZoneOffset.UTC
        ));
        p2.setCloseTime(2L);

        OffsetDateTime from = OffsetDateTime.of(
                2026, 10, 30,
                10, 7, 10, 10,
                ZoneOffset.UTC
        );

        OffsetDateTime to = OffsetDateTime.of(
                2026, 10, 30,
                10, 22, 10, 10,
                ZoneOffset.UTC
        );

        priceRepository.save(p1);
        priceRepository.save(p2);

        PriceResponse latestPrice = priceService.getCurrentPrice();
        AvgPriceResponse averagePrice = priceService.getAvgPrice(from, to);
        TrendResponse trendPrice = priceService.getTrendByTime(from, to);
        PagedPriceResponse pagedPrices =
                priceService.getAllByFetchedAt(from, to, 0, 20);


        assertEquals(0, BigDecimal.valueOf(500)
                .compareTo(latestPrice.price()));
        assertEquals(0, new BigDecimal("450.00")
                .compareTo(averagePrice.averagePrice()));
        assertEquals(Trend.UPWARD, trendPrice.trend());
        assertEquals(2, pagedPrices.totalElements());
    }
}
