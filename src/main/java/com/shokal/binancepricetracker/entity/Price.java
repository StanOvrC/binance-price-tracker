package com.shokal.binancepricetracker.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Getter
@Setter
@Table(name = "price")
@NoArgsConstructor
public class Price {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "symbol")
    private String symbol;
    @Column(name = "price")
    private BigDecimal price;
    @Column(name = "fetched_at")
    private OffsetDateTime fetchedAt;
    @Column(name = "close_time")
    private Long closeTime;
}
