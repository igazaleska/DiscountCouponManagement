package com.example.discountcouponmanagement.exception;

import java.io.Serial;

public class DiscountCouponManagementException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public DiscountCouponManagementException(String message) {
        super(message);
    }

    public DiscountCouponManagementException(String message, Throwable cause) {
        super(message, cause);
    }

    public DiscountCouponManagementException(Throwable cause) {
        super(cause);
    }
}
