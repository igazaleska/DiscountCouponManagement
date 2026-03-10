package com.example.discountcouponmanagement.exception;

import com.example.discountcouponmanagement.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class CustomExceptionHandler {

   @ExceptionHandler(DiscountCouponManagementException.class)
    public ResponseEntity<ErrorResponse> handleDiscountCouponUsageException(DiscountCouponManagementException ex) {
        ErrorResponse errorResponse = new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
}
