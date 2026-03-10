package com.example.discountcouponmanagement;

import com.example.discountcouponmanagement.exception.DiscountCouponManagementException;
import com.example.discountcouponmanagement.geolocation.IpapiService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IpapiServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private IpapiService ipapiService;

    private static final String TEST_IP_ADDRESS = "170.85.28.101";

    @Test
    void getISOCountryCodeForTestIPAddress() {
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn("PL");

        String result = ipapiService.getCountryISOCode(TEST_IP_ADDRESS);

        Assertions.assertEquals("PL", result);
    }

    @Test
    void testGetISOCountryCodeForTestLocalhostIPv4() {
        Assertions.assertThrowsExactly(DiscountCouponManagementException.class,
                () -> ipapiService.getCountryISOCode("127.0.0.1"),
                "Unable to determine country code 'Undefined' for for IP: 127.0.0.1");
    }

    @Test
    void testGetISOCountryCodeForNullIPAddress() {
        Assertions.assertThrowsExactly(DiscountCouponManagementException.class,
                () -> ipapiService.getCountryISOCode(null),
                "Unable to determine country code 'Undefined' for for IP: null");
    }

    @Test
    void testThrowExceptionWhenLocalhostIPv6() {
        Assertions.assertThrowsExactly(DiscountCouponManagementException.class,
                () -> ipapiService.getCountryISOCode("0:0:0:0:0:0:0:1"),
                "Unable to determine country code 'Undefined' for for IP: 0:0:0:0:0:0:0:1");
    }

    @Test
    void testThrowExceptionForConnectionRefused() {
        when(restTemplate.getForObject(anyString(), eq(String.class)))
                .thenThrow(new RestClientException("Connection refused"));

        Assertions.assertThrowsExactly(DiscountCouponManagementException.class,
                () -> ipapiService.getCountryISOCode(TEST_IP_ADDRESS),
                "Error fetching country from IP: " + TEST_IP_ADDRESS);
    }
}
