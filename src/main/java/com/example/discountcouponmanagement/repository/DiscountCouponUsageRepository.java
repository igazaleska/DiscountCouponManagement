package com.example.discountcouponmanagement.repository;

import com.example.discountcouponmanagement.entity.DiscountCouponUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DiscountCouponUsageRepository extends JpaRepository<DiscountCouponUsage, Long> {

    boolean existsByDiscountCoupon_DiscountCouponCodeIgnoreCaseAndUserId(String discountCouponCode, Long userId);
}
