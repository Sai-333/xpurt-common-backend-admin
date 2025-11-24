# Payment Service Mock - API Documentation

## Overview

The payment service is mocked using `StripePaymentService` which implements the `PaymentService` interface. This mock implementation returns successful payment results for development and testing purposes.

## Payment Service Interface

### Location
- **Interface**: `com.xpurt.common.infra.adapters.payment.PaymentService`
- **Mock Implementation**: `com.xpurt.common.infra.adapters.payment.StripePaymentService`

### Methods
### hello
#### 1. processPayment()

**Request:**
```java
PaymentResult processPayment(
    String invoiceId,           // e.g., "subscription_{orgId}"
    BigDecimal amount,          // Total payment amount
    String currency,            // e.g., "USD"
    Map<String, Object> metadata // Additional metadata
)
```

**Response:**
```java
PaymentResult {
    paymentId: "mock_payment_{timestamp}",           // e.g., "mock_payment_1734924638123"
    providerTransactionId: "stripe_mock_{timestamp}", // e.g., "stripe_mock_1734924638123"
    status: PaymentStatus.SUCCESS,                   // Always SUCCESS in mock
    amount: {original_amount},                        // Preserved from request
    currency: {original_currency},                    // Preserved from request
    failureReason: null                              // Always null in mock
}
```

**Example Request:**
```java
Map<String, Object> metadata = new HashMap<>();
metadata.put("orgId", "c7f22279-7f6f-48f5-9090-d694147cf9a6");
metadata.put("planId", "00000000-0000-0000-0000-000000000001");
metadata.put("seatsPurchased", 5);

PaymentResult result = paymentService.processPayment(
    "subscription_c7f22279-7f6f-48f5-9090-d694147cf9a6",
    new BigDecimal("149.95"),  // 29.99 * 5 seats * 1 month
    "USD",
    metadata
);
```

**Example Response:**
```json
{
    "paymentId": "mock_payment_1734924638123",
    "providerTransactionId": "stripe_mock_1734924638123",
    "status": "SUCCESS",
    "amount": 149.95,
    "currency": "USD",
    "failureReason": null
}
```

#### 2. refundPayment()

**Request:**
```java
PaymentResult refundPayment(
    String paymentId,  // Original payment ID
    BigDecimal amount // Refund amount
)
```

**Response:**
```java
PaymentResult {
    paymentId: {original_payment_id},
    status: PaymentStatus.REFUNDED,
    amount: {refund_amount}
}
```

#### 3. getPaymentStatus()

**Request:**
```java
PaymentStatus getPaymentStatus(String paymentId)
```

**Response:**
```java
PaymentStatus.SUCCESS  // Always returns SUCCESS in mock
```

## Payment Status Enum

```java
public enum PaymentStatus {
    PENDING,
    SUCCESS,
    FAILED,
    REFUNDED
}
```

## Integration with Billing Service

The payment service is automatically injected into `PurchaseSubscriptionUseCase`:

```java
@Service
@RequiredArgsConstructor
public class PurchaseSubscriptionUseCase {
    private final PaymentService paymentService;
    
    // ...
    var paymentResult = paymentService.processPayment(
        "subscription_" + orgId,
        amount,
        plan.getCurrency(),
        metadata
    );
    
    if (paymentResult.getStatus() != PaymentStatus.SUCCESS) {
        throw new RuntimeException("Payment failed: " + paymentResult.getFailureReason());
    }
    // ...
}
```

## Configuration

The mock payment service is automatically used when:
- No `payment.stripe.secret-key` is configured (default)
- The service is running in development mode

**application.yml:**
```yaml
payment:
  stripe:
    secret-key: ${STRIPE_SECRET_KEY:}  # Empty = uses mock
```

## Testing

### Test Purchase Subscription Flow

1. **Get Subscription Plans:**
   ```bash
   GET /billing/plans
   ```

2. **Purchase Subscription:**
   ```bash
   POST /billing/orgs/{orgId}/subscription
   Authorization: Bearer {token}
   Content-Type: application/json
   
   {
     "planId": "00000000-0000-0000-0000-000000000001",
     "seatsPurchased": 5,
     "billingCycle": "MONTHLY"
   }
   ```

3. **Payment Processing (Internal):**
   - Calculates total amount: `pricePerSeatMonthly * seatsPurchased * periodMonths`
   - Calls `paymentService.processPayment()` with metadata
   - Mock returns `SUCCESS` status
   - Subscription is created and saved

4. **Verify Subscription:**
   ```bash
   GET /billing/orgs/{orgId}/subscription
   Authorization: Bearer {token}
   ```

## Mock Behavior

- ✅ Always returns `PaymentStatus.SUCCESS`
- ✅ Generates unique mock payment IDs with timestamps
- ✅ Preserves amount and currency from request
- ✅ Logs payment processing for debugging
- ✅ No actual payment processing occurs
- ✅ No external API calls made

## Production Migration

To use real Stripe payment processing:

1. Set `STRIPE_SECRET_KEY` environment variable
2. Implement actual Stripe API calls in `StripePaymentService.processPayment()`
3. Handle payment failures and webhooks
4. Update `refundPayment()` and `getPaymentStatus()` methods

## Logs

The mock payment service logs all operations:
```
INFO  - Processing payment via Stripe for invoice subscription_{orgId}: {amount} {currency}
INFO  - Processing refund via Stripe for payment {paymentId}: {amount}
INFO  - Checking payment status via Stripe for payment {paymentId}
```

