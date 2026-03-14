package com.example.discountcouponmanagement.repository;

import com.example.discountcouponmanagement.entity.DiscountCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DiscountCouponRepository extends JpaRepository<DiscountCoupon, Long> {

    Optional<DiscountCoupon> findByDiscountCouponCodeIgnoreCase(String discountCouponCode);

    Long deleteByDiscountCouponCodeIgnoreCase(String discountCouponCode);
}

