# Discount Coupon Management Application

It is a REST service responsible for managing discount coupons.
It allows to create and register usage of a discount coupon.

## Assumptions
- The discount coupon code is unique and case-insensitive.
- Usage of a discount coupon is limited by maximum usage count.
- The discount coupon is only valid for users from a defined country.

Application works in 2 modes: with and without user.
When the userId is set:
- if the user is set: application checks if user already used the discount coupon code
- when user is not set: application checks if the discount coupon code has not reached maximum usage count

## API Endpoints
Refer to API.md for detailed API documentation.

## IP Geolocation Service (ipapi)
This application uses external IP Geolocation Service (https://ipapi.co) to determine the country of the user based on their IP address.

## Troubleshooting
###SSL/TLS Handshake Error
In case of errors: PKIX path building failed' or 'unable to find valid certification path'
you need to import ipapi certificate into Java truststore.
1. Download the certificate from ipapi website https://ipapi.co
2. Import it into Java truststore:
keytool -import -alias ipapi -file ipapi.crt -keystore $JAVA_HOME/lib/security/cacerts -storepass changeit