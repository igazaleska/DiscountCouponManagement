package com.example.discountcouponmanagement.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.lang.NonNull;

public class DiscountCouponDto {

    @JsonProperty(required = true)
    private String discountCouponCode;

    @JsonProperty(required = true)
    private Integer maxUsageCount;

    @JsonProperty(required = true)
    private String countryISOCode;

    public DiscountCouponDto(String discountCouponCode, Integer maxUsageCount, String countryISOCode) {
        this.discountCouponCode = discountCouponCode;
        this.maxUsageCount = maxUsageCount;
        this.countryISOCode = countryISOCode;
    }

    public String getCountryISOCode() {
        return countryISOCode;
    }

    public Integer getMaxUsageCount() {
        return maxUsageCount;
    }

    @NonNull
    public String getDiscountCouponCode() {
        return discountCouponCode;
    }

    @Override
    public String toString() {
        return "DiscountCouponDto{" +
                "discountCouponCode='" + discountCouponCode + '\'' +
                ", maxUsageCount=" + maxUsageCount +
                ", countryOfUsage=" + countryISOCode +
                '}';
    }
}
