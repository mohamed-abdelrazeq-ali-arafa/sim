# Broadleaf Simulated Payment Gateway (v2.2.1.2 Compatible)

A **TEST-ONLY** simulated payment gateway integration for Broadleaf Microservices 2.2.1.2.

## ⚠️ Important

This is for **TESTING AND DEVELOPMENT ONLY**. Do not use in production!

---

## Quick Start

### Option 1: Copy Source Files to PaymentTransactionServices

Since this module requires Broadleaf's Maven repository access for dependencies, the simplest approach is to copy the source files directly into your Broadleaf project.

**Copy these folders to your PaymentTransactionServices:**

```
YOUR_BROADLEAF/services/paymenttransactionservices/src/main/java/com/broadleafcommerce/
├── payment/service/gateway/
│   ├── SimHostedGatewayConfiguration.java
│   ├── SimHostedGatewayPaymentValidator.java
│   ├── SimHostedGatewayRollbackService.java
│   ├── SimHostedGatewayTransactionService.java
│   └── SimHostedGatewayType.java
└── vendor/simhosted/
    ├── SimHostedGatewayAutoConfiguration.java
    ├── service/
    │   ├── SimHostedConfigurationProperties.java
    │   ├── SimHostedMessageConstants.java
    │   └── SimHostedTransactionStore.java
    └── web/
        ├── SimHostedPaymentPageController.java
        └── SimHostedRecurringController.java
```

**Also copy:**
```
src/main/resources/META-INF/spring.factories
src/main/resources/templates/sim-hosted-payment.html
```

### Option 2: Build as Maven Module

If you have access to Broadleaf's Maven repository:

```bash
cd broadleafgateway
mvn clean install
```

Then add the dependency to your PaymentTransactionServices `pom.xml`:

```xml
<dependency>
    <groupId>com.broadleafcommerce.vendor</groupId>
    <artifactId>broadleaf-sim-hosted-gateway</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

---

## Configuration

### PaymentTransactionServices (application.yml)

```yaml
broadleaf:
  sim-hosted-gateway:
    hosted-page-base-url: http://localhost:8086
    signing-secret: change-me-in-production
    enabled: true
```

### CartOperationServices (application.yml)

```yaml
broadleaf:
  cartoperation:
    service:
      checkout:
        checkout-payment-method-options:
          - payment-method-type: CREDIT_CARD
            payment-method-gateway-type: SIM_HOSTED_GATEWAY
        checkout-transaction-types:
          SIM_HOSTED_GATEWAY: AUTHORIZE_AND_CAPTURE
        payment-gateway-priorities:
          - SIM_HOSTED_GATEWAY
```

---

## Verify Integration

### 1. Check Startup Logs

After restarting your services, look for:

```
Creating bean 'simHostedGatewayConfiguration'
Creating bean 'simHostedGatewayTransactionService'
Creating bean 'simHostedGatewayPaymentValidator'
Creating bean 'simHostedGatewayRollbackService'
```

### 2. Gateway Discovery API

```bash
curl http://localhost:8447/payment-transaction-services/gateways
```

Should include `SIM_HOSTED_GATEWAY` in the response.

### 3. Test Transaction

The gateway uses an in-memory transaction store. You can test via:

- Full checkout flow through the storefront
- Direct API calls to the recurring controller

---

## Supported Operations

| Operation | Supported | Notes |
|-----------|-----------|-------|
| AUTHORIZE_AND_CAPTURE | ✅ | Primary operation |
| REFUND | ✅ | Full refund only |
| AUTHORIZE | ❌ | Not implemented |
| CAPTURE | ❌ | Not implemented |
| REVERSE_AUTHORIZE | ❌ | Not implemented |
| DETACHED_CREDIT | ❌ | Not implemented |

---

## No Liquibase Required

This gateway module is **purely Java code**. It does NOT create any database tables. All transaction data is stored in memory and lost on restart.

---

## Project Structure

```
broadleafgateway/
├── pom.xml                          # Maven config with microservice-flex-parent 2.2.1.2
├── README.md                        # This file
└── src/main/
    ├── java/com/broadleafcommerce/
    │   ├── payment/service/gateway/ # Core gateway interfaces
    │   │   ├── SimHostedGatewayConfiguration.java
    │   │   ├── SimHostedGatewayPaymentValidator.java
    │   │   ├── SimHostedGatewayRollbackService.java
    │   │   ├── SimHostedGatewayTransactionService.java
    │   │   └── SimHostedGatewayType.java
    │   └── vendor/simhosted/        # Vendor-specific code
    │       ├── SimHostedGatewayAutoConfiguration.java
    │       ├── service/
    │       │   ├── SimHostedConfigurationProperties.java
    │       │   ├── SimHostedMessageConstants.java
    │       │   └── SimHostedTransactionStore.java
    │       └── web/
    │           ├── SimHostedPaymentPageController.java
    │           └── SimHostedRecurringController.java
    └── resources/
        ├── META-INF/spring.factories  # Spring Boot 2.x auto-config
        └── templates/
            └── sim-hosted-payment.html  # Hosted payment page template

```

---

## Compatibility

- **Broadleaf Version**: 2.2.1.2
- **Java Version**: 11 (inherited from parent)
- **Spring Boot Version**: 2.x (inherited from parent)

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Gateway not found | Verify `spring.factories` was copied |
| Beans not registered | Check component scan packages |
| Transaction fails | Enable debug logging for `com.broadleafcommerce.payment.service.gateway` |

---

## References

- [Broadleaf Payment Gateway Module](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/create-a-payment-gateway-module)
- [Key Components](https://developer.broadleafcommerce.com/shared-concepts/cart-and-order-concepts/payments/payment-gateway-common/key-components)
