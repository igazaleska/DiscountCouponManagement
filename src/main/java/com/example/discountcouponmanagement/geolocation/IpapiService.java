package com.example.discountcouponmanagement.geolocation;

import com.example.discountcouponmanagement.exception.DiscountCouponManagementException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class IpapiService implements Geolocation {

    private static final String IPAPI_URL = "https://ipapi.co/";
    private static final String COUNTRY_CODE = "/country_code/";

    private final RestTemplate restTemplate;

    public IpapiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public String getCountryISOCode(String ipAddress) {
        try {
            String url = IPAPI_URL + ipAddress + COUNTRY_CODE;
            String countryCode = restTemplate.getForObject(url, String.class);

            if (countryCode == null || countryCode.isBlank() || countryCode.equals("Undefined")) {
                throw new DiscountCouponManagementException("Unable to determine country code '" + countryCode + "' for for IP: " + ipAddress);
            }

            return countryCode;
        } catch (Exception e) {
            throw new DiscountCouponManagementException("Error fetching country from IP: " + ipAddress, e);
        }
    }
}
