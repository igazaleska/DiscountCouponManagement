package com.example.discountcouponmanagement.controller;

import com.example.discountcouponmanagement.dto.DiscountCouponDto;
import com.example.discountcouponmanagement.entity.DiscountCoupon;
import com.example.discountcouponmanagement.service.DiscountCouponService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/discount-coupons")
public class DiscountCouponController {

    private final DiscountCouponService service;

    public DiscountCouponController(DiscountCouponService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Void> createDiscountCoupon(@RequestBody DiscountCouponDto discountCoupon) {
        service.saveDiscountCoupon(discountCoupon);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping
    public DiscountCoupon getDiscountCoupon(@RequestParam String discountCouponCode) {
        return service.getDiscountCoupon(discountCouponCode);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteDiscountCoupon(@RequestParam String discountCouponCode) {
        service.deleteDiscountCoupon(discountCouponCode);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{discountCouponCode}/register-usage")
    public ResponseEntity<Void> registerUsageOfDiscountCoupon(@PathVariable String discountCouponCode, HttpServletRequest request) {
        String userIpAddress = request.getRemoteAddr();

        service.registerUsageOfDiscountCoupon(discountCouponCode, userIpAddress, null);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{discountCouponCode}/users/{userId}/register-usage")
    public ResponseEntity<Void> registerUsageOfDiscountCoupon(@PathVariable String discountCouponCode, @PathVariable Long userId, HttpServletRequest request) {
        String ipAddress = request.getRemoteAddr();

        service.registerUsageOfDiscountCoupon(discountCouponCode, ipAddress, userId);
        return ResponseEntity.ok().build();
    }
}
