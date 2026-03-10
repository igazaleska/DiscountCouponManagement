package com.example.discountcouponmanagement.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class DiscountCoupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String discountCouponCode;

    @Column(nullable = false)
    private LocalDateTime creationDate;

    @Column(nullable = false)
    private Integer maxUsageCount;

    @Column(nullable = false)
    private Integer currentUsageCount;

    @Column(nullable = false, length = 2)
    private String countryISOCode;

    @OneToMany(mappedBy = "discountCoupon", cascade = CascadeType.ALL)
    private final List<DiscountCouponUsage> discountCouponUsages = new ArrayList<>();

    protected DiscountCoupon() {}

    public DiscountCoupon(String discountCouponCode, LocalDateTime creationDate, Integer maxUsageCount, Integer currentUsageCount, String countryISOCode) {
        this.discountCouponCode = discountCouponCode;
        this.creationDate = creationDate;
        this.maxUsageCount = maxUsageCount;
        this.currentUsageCount = currentUsageCount;
        this.countryISOCode = countryISOCode;
    }

    public String getDiscountCouponCode() {
        return discountCouponCode;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public Integer getMaxUsageCount() {
        return maxUsageCount;
    }

    public Integer getCurrentUsageCount() {
        return currentUsageCount;
    }

    public String getCountryISOCode() {
        return countryISOCode;
    }

    public void registerUsage(Long userId) {
        DiscountCouponUsage discountCouponUsage = new DiscountCouponUsage(userId, this);
        discountCouponUsages.add(discountCouponUsage);
        currentUsageCount = currentUsageCount == null ? 1 : currentUsageCount + 1;
    }

    @Override
    public String toString() {
        return "DiscountCoupon{" +
                "id=" + id +
                ", discountCouponCode='" + discountCouponCode + '\'' +
                ", creationDate=" + creationDate +
                ", maxUsageCount=" + maxUsageCount +
                ", currentUsageCount=" + currentUsageCount +
                ", countryOfUsage='" + countryISOCode + '\'' +
                ", discountCouponUsages=" + discountCouponUsages +
                '}';
    }
}
