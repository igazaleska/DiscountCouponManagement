package com.example.discountcouponmanagement.exception;

public class InvalidDiscountCouponException extends RuntimeException {

    public InvalidDiscountCouponException(String message) {
        super(message);
    }

    public InvalidDiscountCouponException(String message, Throwable cause) {
        super(message, cause);
    }
}
