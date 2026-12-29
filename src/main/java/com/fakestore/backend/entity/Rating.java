package com.fakestore.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

/**
 * Embeddable value object representing a product's rating summary.
 * Stored as rating_rate and rating_count columns inside the products table
 * to avoid an unnecessary join for a strictly 1:1 owned value.
 */
@Embeddable
public class Rating {

    @Column(name = "rating_rate", precision = 3, scale = 1, nullable = false)
    private BigDecimal rate;

    @Column(name = "rating_count", nullable = false)
    private Integer count;

    public Rating() {
    }

    public Rating(BigDecimal rate, Integer count) {
        this.rate = rate;
        this.count = count;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
