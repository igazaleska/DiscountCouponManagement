package com.example.discountcouponmanagement.entity;

import jakarta.persistence.*;

@Entity
public class DiscountCouponUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "coupon_id")
    private DiscountCoupon discountCoupon;

    @Column(nullable = true)
    private Long userId;

    public DiscountCouponUsage(Long userId, DiscountCoupon discountCoupon) {
        this.userId = userId;
        this.discountCoupon = discountCoupon;
    }

    protected DiscountCouponUsage() {
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public DiscountCoupon getDiscountCoupon() {
        return discountCoupon;
    }

    @Override
    public String toString() {
        return "DiscountCouponUsage{" +
                "id=" + id +
                ", discountCoupon=" + discountCoupon +
                ", userId=" + userId +
                '}';
    }
}
