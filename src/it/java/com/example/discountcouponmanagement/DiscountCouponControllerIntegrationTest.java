package com.example.discountcouponmanagement;

import com.example.discountcouponmanagement.dto.DiscountCouponDto;
import com.example.discountcouponmanagement.geolocation.Geolocation;
import com.example.discountcouponmanagement.repository.DiscountCouponRepository;
import com.example.discountcouponmanagement.repository.DiscountCouponUsageRepository;
import com.example.discountcouponmanagement.service.DiscountCouponService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@AutoConfigureMockMvc
class DiscountCouponControllerIntegrationTest {

    @Autowired
    DiscountCouponService service;

    @Autowired
    DiscountCouponRepository repository;

    @Autowired
    DiscountCouponUsageRepository usageRepository;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Geolocation geolocation;

    @BeforeEach
    void setup() {
        usageRepository.deleteAll();
        repository.deleteAll();

        when(geolocation.getCountryISOCode(anyString())).thenReturn("US");
    }

    @Test
    void testSaveDiscountCouponReturns200() throws Exception {
        mockMvc.perform(post("/api/discount-coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"discountCouponCode\": \"SUMMER\", \"maxUsageCount\": 5, \"countryISOCode\": \"US\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void testSaveDuplicatedDiscountCouponReturns409() throws Exception {
        service.saveDiscountCoupon(new DiscountCouponDto("SUMMER", 5, "US"));

        mockMvc.perform(post("/api/discount-coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"discountCouponCode\": \"SUMMER\", \"maxUsageCount\": 5, \"countryISOCode\": \"US\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Discount coupon with code 'SUMMER' already exists."));
    }

    @Test
    void testGetDiscountCouponReturns200() throws Exception {
        service.saveDiscountCoupon(new DiscountCouponDto("SUMMER", 5, "US"));

        mockMvc.perform(get("/api/discount-coupons?discountCouponCode=SUMMER"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetNonExistingDiscountCouponReturns404() throws Exception {
        mockMvc.perform(get("/api/discount-coupons?discountCouponCode=TROLL"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("No discount coupon found with code 'TROLL'."));
    }

    @Test
    void testRegisterUsageOfDiscountCouponReturns200() throws Exception {
        service.saveDiscountCoupon(new DiscountCouponDto("SUMMER", 5, "US"));

        mockMvc.perform(post("/api/discount-coupons/SUMMER/register-usage")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }


    @Test
    void testRegisterUsageNonExistingDiscountCouponReturns404() throws Exception {
        mockMvc.perform(post("/api/discount-coupons/troll/register-usage")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Discount discountCoupon 'troll' does not exist."));
    }

    @Test
    void testRegisterUsageOfDiscountCouponByUserReturns200() throws Exception {
        service.saveDiscountCoupon(new DiscountCouponDto("SUMMER", 5, "US"));

        mockMvc.perform(post("/api/discount-coupons/summer/users/123/register-usage")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void testRegisterUsageNonExistingDiscountCouponByUserReturns404() throws Exception {
        mockMvc.perform(post("/api/discount-coupons/troll/users/123/register-usage")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Discount discountCoupon 'troll' does not exist."));
    }

    @Test
    void testRegisterUsageOfDiscountCouponByUserAlreadyUsedReturns409() throws Exception {
        service.saveDiscountCoupon(new DiscountCouponDto("SUMMER", 5, "US"));

        mockMvc.perform(post("/api/discount-coupons/summer/users/123/register-usage")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/discount-coupons/summer/users/123/register-usage")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("User '123' has already used discount discountCoupon 'summer'"));
    }

    @Test
    void testRegisterUsageOfDiscountCouponMaxLimitReachedReturns400() throws Exception {
        service.saveDiscountCoupon(new DiscountCouponDto("SUMMER", 1, "US"));

        mockMvc.perform(post("/api/discount-coupons/summer/users/123/register-usage")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/discount-coupons/summer/users/456/register-usage")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Discount discountCoupon 'summer' has reached its maximum usage limit."));
    }

    @Test
    void testRegisterUsageOfDiscountCouponFromWrongLocationReturns400() throws Exception {
        when(geolocation.getCountryISOCode(anyString())).thenReturn("PL");

        service.saveDiscountCoupon(new DiscountCouponDto("SUMMER", 5, "US"));
        mockMvc.perform(post("/api/discount-coupons/summer/register-usage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(request -> {
                            request.setRemoteAddr("1.2.3.4");
                            return request;
                        }))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Discount discountCoupon 'summer' cannot be used from the current location."));
    }

    @Test
    void testSaveDiscountCouponWithInvalidCountryISOCodeReturns400() throws Exception {
        mockMvc.perform(post("/api/discount-coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"discountCouponCode\": \"SUMMER\", \"maxUsageCount\": 5, \"countryISOCode\": \"XX\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid country ISO code: 'XX'. It must be a valid ISO 3166-1 alpha-2 code."));
    }

    @Test
    void testDeleteDiscountCoupon() throws Exception {
        service.saveDiscountCoupon(new DiscountCouponDto("FALL", 5, "US"));

        mockMvc.perform(delete("/api/discount-coupons?discountCouponCode=FALL")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDeleteNonExistingDiscountCoupon() throws Exception {
        mockMvc.perform(delete("/api/discount-coupons?discountCouponCode=FALL")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

}
