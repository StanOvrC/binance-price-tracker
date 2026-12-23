package com.shokal.binancepricetracker.repository;

import com.shokal.binancepricetracker.entity.Price;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

public interface PriceRepository extends JpaRepository<Price, Long> {
    Optional<Price> findFirstByOrderByFetchedAtDesc();

    @Query(value = "SELECT AVG(price) FROM price WHERE fetched_at BETWEEN :from AND :to", nativeQuery = true)
    Optional<BigDecimal> findAveragePriceBetween(@Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to);

    Page<Price> findAllByFetchedAtBetween(OffsetDateTime from, OffsetDateTime to, Pageable pageable);

    Optional<Price> findFirstByFetchedAtBetweenOrderByFetchedAtAsc(OffsetDateTime from, OffsetDateTime to);

    Optional<Price> findFirstByFetchedAtBetweenOrderByFetchedAtDesc(OffsetDateTime from, OffsetDateTime to);

    boolean existsBySymbolAndCloseTime(String symbol, Long closeTime);
}
