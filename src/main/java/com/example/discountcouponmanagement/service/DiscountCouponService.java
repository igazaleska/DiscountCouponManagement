package com.example.discountcouponmanagement.service;

import com.example.discountcouponmanagement.dto.DiscountCouponDto;
import com.example.discountcouponmanagement.entity.DiscountCoupon;
import com.example.discountcouponmanagement.exception.DiscountCouponConflictException;
import com.example.discountcouponmanagement.exception.DiscountCouponNotFoundException;
import com.example.discountcouponmanagement.exception.InvalidDiscountCouponException;
import com.example.discountcouponmanagement.geolocation.Geolocation;
import com.example.discountcouponmanagement.repository.DiscountCouponRepository;
import com.example.discountcouponmanagement.repository.DiscountCouponUsageRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Locale;

@Service
public class DiscountCouponService {

    private static final Logger log = LoggerFactory.getLogger(DiscountCouponService.class);

    private final DiscountCouponRepository repository;
    private final DiscountCouponUsageRepository usageRepository;
    private final Geolocation geolocationService;

    @PersistenceContext
    private EntityManager entityManager;

    public DiscountCouponService(DiscountCouponRepository repository, DiscountCouponUsageRepository usageRepository, Geolocation geolocationService) {
        this.repository = repository;
        this.usageRepository = usageRepository;
        this.geolocationService = geolocationService;
    }

    public void saveDiscountCoupon(DiscountCouponDto discountCouponDto) {
        log.debug("Creating discount coupon from: {}", discountCouponDto);

        checkIfCountryISOCodeIsValid(discountCouponDto.getCountryISOCode());

        DiscountCoupon discountCoupon = new DiscountCoupon(
                discountCouponDto.getDiscountCouponCode(),
                LocalDateTime.now(),
                discountCouponDto.getMaxUsageCount(),
                discountCouponDto.getCountryISOCode()
        );
        try {
            repository.save(discountCoupon);
        } catch (DataIntegrityViolationException e) {
            throw new DiscountCouponConflictException("Discount coupon with code '" + discountCoupon.getDiscountCouponCode() + "' already exists.");
        }

        log.debug("Saved discount coupon: {}", discountCoupon);
    }

    @Transactional
    public void deleteDiscountCoupon(String discountCouponCode) {
        log.debug("Deleting discount coupon with code '{}'", discountCouponCode);
        Long deletedDiscountCouponCount = repository.deleteByDiscountCouponCodeIgnoreCase(discountCouponCode);
        log.debug("Deleted '{}' discount coupon with code '{}'", deletedDiscountCouponCount, discountCouponCode);
    }

    public DiscountCoupon getDiscountCoupon(String discountCouponCode) {
        log.debug("Getting discount coupon with code: {}", discountCouponCode);
        DiscountCoupon discountCoupon = repository.findByDiscountCouponCodeIgnoreCase(discountCouponCode)
                .orElseThrow(() -> new DiscountCouponNotFoundException("No discount coupon found with code '" + discountCouponCode + "'."));
        log.debug("Found discount coupon: {}", discountCoupon);
        return discountCoupon;
    }

    @Transactional
    public void registerUsageOfDiscountCoupon(String discountCouponCode, String ipAddress, Long userId) {
        log.debug("Registering usage of discount coupon '{}' from IP '{}' for user '{}'", discountCouponCode, ipAddress, userId);
        DiscountCoupon discountCoupon = repository.findByDiscountCouponCodeIgnoreCase(discountCouponCode)
                .orElseThrow(() -> new DiscountCouponNotFoundException("Discount discountCoupon '" + discountCouponCode + "' does not exist."));

        if (!discountCoupon.getCountryISOCode().equals(geolocationService.getCountryISOCode(ipAddress))) {
            throw new InvalidDiscountCouponException("Discount discountCoupon '" + discountCouponCode + "' cannot be used from the current location.");
        }

        if (discountCoupon.getCurrentUsageCount() >= discountCoupon.getMaxUsageCount()) {
            throw new InvalidDiscountCouponException("Discount discountCoupon '" + discountCouponCode + "' has reached its maximum usage limit.");
        }

        entityManager.refresh(discountCoupon);

        if (userId != null && usageRepository.existsByDiscountCoupon_DiscountCouponCodeIgnoreCaseAndUserId(discountCouponCode, userId)) {
            throw new DiscountCouponConflictException("User '" + userId + "' has already used discount discountCoupon '" + discountCouponCode + "'");
        }

        discountCoupon.registerUsage(userId);
        repository.saveAndFlush(discountCoupon);
        entityManager.refresh(discountCoupon);

        log.debug("Registered usage of discount coupon '{}'. Current usage count: {}", discountCouponCode, discountCoupon.getCurrentUsageCount());
    }

    private void checkIfCountryISOCodeIsValid(String countryISOCode) {
        log.debug("Validating country ISO code: '{}'", countryISOCode);
        if (countryISOCode == null || countryISOCode.isBlank() || !Arrays.asList(Locale.getISOCountries()).contains(countryISOCode.toUpperCase())) {
            throw new InvalidDiscountCouponException("Invalid country ISO code: '" + countryISOCode + "'. It must be a valid ISO 3166-1 alpha-2 code.");
        }
        log.debug("Country ISO code '{}' is valid.", countryISOCode);
    }
}
