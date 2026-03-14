package com.example.discountcouponmanagement;

import com.example.discountcouponmanagement.dto.DiscountCouponDto;
import com.example.discountcouponmanagement.exception.DiscountCouponConflictException;
import com.example.discountcouponmanagement.exception.DiscountCouponNotFoundException;
import com.example.discountcouponmanagement.exception.InvalidDiscountCouponException;
import com.example.discountcouponmanagement.geolocation.Geolocation;
import com.example.discountcouponmanagement.repository.DiscountCouponRepository;
import com.example.discountcouponmanagement.repository.DiscountCouponUsageRepository;
import com.example.discountcouponmanagement.service.DiscountCouponService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.mockito.Mockito.when;

@SpringBootTest
@ExtendWith(SpringExtension.class)
class DiscountCouponServiceIntegrationTest {

    @Autowired
    private DiscountCouponService service;

    @Autowired
    private DiscountCouponRepository repository;

    @Autowired
    private DiscountCouponUsageRepository usageRepository;

    @MockitoBean
    private Geolocation geolocation;

    @BeforeEach
    void cleanup() {
        usageRepository.deleteAll();
        repository.deleteAll();
    }

    @Test
    void testSaveDiscountCoupon() {
        DiscountCouponDto dto = new DiscountCouponDto("WIOSNA", 5, "PL");
        service.saveDiscountCoupon(dto);

        Assertions.assertTrue(repository.findByDiscountCouponCodeIgnoreCase("WIOSNA").isPresent());
    }

    @Test
    void testThrowExceptionWhenSavingExistingDiscountCoupon() {
        DiscountCouponDto dto = new DiscountCouponDto("WIOSNA", 5, "PL");
        service.saveDiscountCoupon(dto);

        Assertions.assertThrowsExactly(DiscountCouponConflictException.class,
                () -> service.saveDiscountCoupon(dto),
                "Discount coupon with code 'WIOSNA' already exists.");
    }

    @Test
    void testThrowExceptionWhenSavingDiscountCouponWithInvalidCountryISOCode() {
        DiscountCouponDto dto = new DiscountCouponDto("LATO", 5, "XX");

        Assertions.assertThrowsExactly(InvalidDiscountCouponException.class,
                () -> service.saveDiscountCoupon(dto), 
                "Invalid country ISO code 'XX'.");
        Assertions.assertFalse(repository.findByDiscountCouponCodeIgnoreCase("LATO").isPresent());
    }

    @Test
    void testGetDiscountCoupon() {
        DiscountCouponDto dto = new DiscountCouponDto("ZIMA", 5, "PL");
        service.saveDiscountCoupon(dto);

        Assertions.assertTrue(repository.findByDiscountCouponCodeIgnoreCase("zima").isPresent());
        Assertions.assertEquals("PL", service.getDiscountCoupon("zima").getCountryISOCode());
        Assertions.assertEquals(5, service.getDiscountCoupon("zima").getMaxUsageCount());
        Assertions.assertEquals(0, service.getDiscountCoupon("zima").getCurrentUsageCount());
        Assertions.assertNotNull(service.getDiscountCoupon("zima").getCreationDate());
    }

    @Test
    void testThrowExceptionWhenGettingNonExistingDiscountCoupon() {
        Assertions.assertThrowsExactly(DiscountCouponNotFoundException.class,
                () -> service.getDiscountCoupon("TROLL"), 
                "No discount coupon found with code 'TROLL'.");
    }

    @Test
    void testThrowExceptionWhenGettingDiscountCouponWithNullCode() {
        Assertions.assertThrowsExactly(DiscountCouponNotFoundException.class,
                () -> service.getDiscountCoupon(null), 
                "No discount coupon found with code 'null'.");
    }

    @Test
    void testThrowExceptionWhenGettingDiscountCouponWithEmptyCode() {
        Assertions.assertThrowsExactly(DiscountCouponNotFoundException.class,
                () -> service.getDiscountCoupon(""), 
                "No discount coupon found with code ''.");
    }

    @Test
    void testCurrentUsageCountIsIncrementedWhenRegisteringUsageOfDiscountCoupon() {
        when(geolocation.getCountryISOCode("1.2.3.4")).thenReturn("PL");

        DiscountCouponDto dto = new DiscountCouponDto("URODZINY", 5, "PL");
        service.saveDiscountCoupon(dto);
        service.registerUsageOfDiscountCoupon("URODZINY", "1.2.3.4", 123L);
        service.registerUsageOfDiscountCoupon("URODZINY", "1.2.3.4", 456L);

        Assertions.assertEquals(2, 
                service.getDiscountCoupon("URODZINY").getCurrentUsageCount());
        Assertions.assertEquals(5,
                service.getDiscountCoupon("URODZINY").getMaxUsageCount());
        Assertions.assertTrue(usageRepository.existsByDiscountCoupon_DiscountCouponCodeIgnoreCaseAndUserId("URODZINY", 123L));
        Assertions.assertTrue(usageRepository.existsByDiscountCoupon_DiscountCouponCodeIgnoreCaseAndUserId("URODZINY", 456L));
    }

    @Test
    void testThrowExceptionWhenUserAlreadyUsedDiscountCoupon() {
        when(geolocation.getCountryISOCode("1.2.3.4")).thenReturn("PL");

        DiscountCouponDto dto = new DiscountCouponDto("URODZINY", 5, "PL");
        service.saveDiscountCoupon(dto);
        service.registerUsageOfDiscountCoupon("URODZINY", "1.2.3.4", 123L);
        
        Assertions.assertThrowsExactly(DiscountCouponConflictException.class,
                () -> service.registerUsageOfDiscountCoupon("URODZINY", "1.2.3.4", 123L), 
                "User '123' has already used discount discountCoupon 'URODZINY'");
    }
    
    @Test
    void testThrowExceptionWhenRegisteringUsageOfDiscountCouponThatReachedMaxUsageLimit() {
        when(geolocation.getCountryISOCode("1.2.3.4")).thenReturn("PL");

        DiscountCouponDto dto = new DiscountCouponDto("URODZINY", 3, "PL");
        service.saveDiscountCoupon(dto);
        service.registerUsageOfDiscountCoupon("URODZINY", "1.2.3.4", 123L);
        service.registerUsageOfDiscountCoupon("URODZINY", "1.2.3.4", 456L);
        service.registerUsageOfDiscountCoupon("URODZINY", "1.2.3.4", 789L);


        Assertions.assertThrowsExactly(InvalidDiscountCouponException.class,
                () -> service.registerUsageOfDiscountCoupon("URODZINY", "1.2.3.4", 1011L),
                "Discount discountCoupon 'URODZINY' has reached its maximum usage limit.");
    }

    @Test
    void testThrowExceptionWhenRegisteringUsageOfNonExistingDiscountCoupon() {
        when(geolocation.getCountryISOCode("1.2.3.4")).thenReturn("PL");

        Assertions.assertThrowsExactly(DiscountCouponNotFoundException.class,
                () -> service.registerUsageOfDiscountCoupon("TROLL", "1.2.3.4", 123L),
                "Discount discountCoupon 'TROLL' does not exist.");
    }
    @Test
    void testThrowExceptionWhenRegisteringUsageOfDiscountCouponFromWrongLocation() {
        when(geolocation.getCountryISOCode("1.2.3.4")).thenReturn("PL");

        DiscountCouponDto dto = new DiscountCouponDto("SPRING", 3, "US");
        service.saveDiscountCoupon(dto);

        Assertions.assertThrowsExactly(InvalidDiscountCouponException.class,
                () -> service.registerUsageOfDiscountCoupon("SPRING", "1.2.3.4", 123L),
                "Discount discountCoupon 'SPRING' cannot be used from the current location.");
    }

    @Test
    void testRegisterUsageOfDiscountCouponWithNullUserId() {
        when(geolocation.getCountryISOCode("1.2.3.4")).thenReturn("PL");
        DiscountCouponDto dto = new DiscountCouponDto("FALL", 5, "PL");
        service.saveDiscountCoupon(dto);
        service.registerUsageOfDiscountCoupon("FALL", "1.2.3.4", null);

        Assertions.assertEquals(1, service.getDiscountCoupon("FALL").getCurrentUsageCount());
    }

    @Test
    void testDeleteDiscountCoupon() {
        DiscountCouponDto dto = new DiscountCouponDto("FALL", 5, "PL");
        service.saveDiscountCoupon(dto);
        service.deleteDiscountCoupon("FALL");

        Assertions.assertThrows(DiscountCouponNotFoundException.class,
                () -> service.getDiscountCoupon("FALL"),
                "No discount coupon found with code 'FALL'.");
    }
    @Test
    void testDeleteNonExistingDiscountCoupon() {
        service.deleteDiscountCoupon("FALL");

        Assertions.assertThrows(DiscountCouponNotFoundException.class,
                () -> service.getDiscountCoupon("FALL"),
                "No discount coupon found with code 'FALL'.");
    }
}
