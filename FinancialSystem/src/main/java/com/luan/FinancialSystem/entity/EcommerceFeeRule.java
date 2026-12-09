package com.luan.FinancialSystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@Table(name = "ecommerce_fee_rule")
public class EcommerceFeeRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ecommerce_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Ecommerce ecommerce;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(precision = 12, scale = 2)
    private BigDecimal minPrice;
    @Column(precision = 12, scale = 2)
    private BigDecimal maxPrice;
    private Integer minWeightGrams;
    private Integer maxWeightGrams;
    @Column(nullable = false, precision = 7, scale = 4)
    private BigDecimal rate;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fixedRate;
    @Column(nullable = false)
    private Integer priority;
}
