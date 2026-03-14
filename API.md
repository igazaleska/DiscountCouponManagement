# Discount Coupon Management - API Documentation

Base URL: `http://localhost:8080/api`

---

## Endpoints

### 1. Create Discount Coupon

`POST /discount-coupons`

Creates a new discount coupon.

**Request Body:**
```json
{
  "discountCouponCode": "LATO",
  "maxUsageCount": 100,
  "countryISOCode": "PL"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `discountCouponCode` | String | Yes | Unique code of the discount coupon (case-insensitive) |
| `maxUsageCount` | Integer | Yes | Maximum number of times the coupon can be used |
| `countryISOCode` | String | Yes | ISO 3166-1 alpha-2 country code (e.g. `PL`, `DE`, `US`) |

**Responses:**

| Status | Description |
|--------|-------------|
| `201 Created` | Discount coupon created successfully |
| `400 Bad Request` | Invalid input data or missing required fields |
| `409 Conflict` | Discount coupon with given code already exists |

---

### 2. Get Discount Coupon

`GET /discount-coupons?discountCouponCode=LATO`

Returns details of a discount coupon by its code.

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `discountCouponCode` | String | Yes | Code of the coupon to retrieve (case-insensitive) |

**Response Body:**
```json
{
  "id": 1,
  "discountCouponCode": "LATO",
  "creationDate": "2026-03-14T10:00:00",
  "maxUsageCount": 100,
  "currentUsageCount": 5,
  "countryISOCode": "PL"
}
```

**Responses:**

| Status | Description |
|--------|-------------|
| `200 OK` | Discount coupon found and returned successfully |
| `404 Not Found` | Discount coupon with given code does not exist |

---

### 3. Delete Discount Coupon

`DELETE /discount-coupons?discountCouponCode=LATO`

Deletes a discount coupon by its code.

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `discountCouponCode` | String | Yes | Code of the coupon to delete (case-insensitive) |

**Responses:**

| Status | Description |
|--------|-------------|
| `204 No Content` | Discount coupon deleted successfully |

---

### 4. Register Coupon Usage (Anonymous)

`POST /discount-coupons/{discountCouponCode}/register-usage`

Registers an anonymous usage of a discount coupon. The client IP address is automatically detected from the request and used for geolocation country validation.

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `discountCouponCode` | String | Yes | Code of the coupon to use (case-insensitive) |

**Responses:**

| Status | Description |
|--------|-------------|
| `200 OK` | Usage registered successfully |
| `400 Bad Request` | Maximum usage count reached / coupon not valid in user's country |
| `404 Not Found` | Discount coupon with given code does not exist |

---

### 5. Register Coupon Usage (Authenticated User)

`POST /discount-coupons/{discountCouponCode}/users/{userId}/register-usage`

Registers a usage of a discount coupon for a specific user. The client IP address is automatically detected from the request and used for geolocation country validation. Additionally checks if the user has already used this coupon.

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `discountCouponCode` | String | Yes | Code of the coupon to use (case-insensitive) |
| `userId` | Long | Yes | ID of the user redeeming the coupon |

**Responses:**

| Status | Description |
|--------|-------------|
| `200 OK` | Usage registered successfully |
| `400 Bad Request` | Maximum usage count reached / coupon not valid in user's country |
| `404 Not Found` | Discount coupon with given code does not exist |
| `409 Conflict` | User has already used this discount coupon |

---

## Error Response Format

All error responses follow the same format:

```json
{
  "status": 404,
  "message": "Discount coupon 'LATO' does not exist."
}
```

