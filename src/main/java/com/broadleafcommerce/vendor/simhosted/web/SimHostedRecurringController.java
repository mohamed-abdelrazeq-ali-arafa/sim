package com.broadleafcommerce.vendor.simhosted.web;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.broadleafcommerce.payment.service.gateway.SimHostedGatewayTransactionService;
import com.broadleafcommerce.paymentgateway.domain.PaymentRequest;
import com.broadleafcommerce.paymentgateway.domain.PaymentResponse;
import com.broadleafcommerce.vendor.simhosted.service.SimHostedMessageConstants;

/**
 * REST controller for triggering recurring/off-session charges.
 * 
 * This endpoint allows testing the recurring charge flow without browser
 * interaction. In production, this would be called by a scheduler or
 * subscription service.
 */
@RestController
@RequestMapping("/recurring")
public class SimHostedRecurringController {

    private static final Logger log = LoggerFactory.getLogger(SimHostedRecurringController.class);

    private final SimHostedGatewayTransactionService transactionService;

    public SimHostedRecurringController(SimHostedGatewayTransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Trigger an off-session recurring charge using a saved reusable token.
     */
    @PostMapping("/charge-now")
    public ResponseEntity<RecurringChargeResponse> chargeNow(@RequestBody RecurringChargeRequest request) {
        log.info("Processing recurring charge: token={}, amount={}",
                request.getReusableToken(), request.getAmount());

        // Build PaymentRequest for the recurring charge
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.paymentId(request.getPaymentId());
        paymentRequest.transactionTotal(request.getAmount());
        paymentRequest.transactionReferenceId("RECURRING-" + System.currentTimeMillis());
        paymentRequest.additionalField(SimHostedMessageConstants.REUSABLE_TOKEN, request.getReusableToken());
        paymentRequest.additionalField(SimHostedMessageConstants.CUSTOMER_ID, request.getCustomerId());

        // Execute the charge via transaction service
        PaymentResponse response = transactionService.authorizeAndCapture(paymentRequest);

        RecurringChargeResponse result = new RecurringChargeResponse(
                response.isSuccessful(),
                response.getGatewayTransactionId(),
                response.getMessage(),
                request.getAmount());

        if (response.isSuccessful()) {
            log.info("Recurring charge successful: txnId={}", response.getGatewayTransactionId());
            return ResponseEntity.ok(result);
        } else {
            log.warn("Recurring charge failed: {}", response.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    // ========== Java 11 Compatible Classes (converted from Java 17 records)
    // ==========

    /**
     * Request DTO for recurring charges.
     */
    public static class RecurringChargeRequest {
        private String reusableToken;
        private BigDecimal amount;
        private String paymentId;
        private String customerId;

        public RecurringChargeRequest() {
        }

        public RecurringChargeRequest(String reusableToken, BigDecimal amount, String paymentId, String customerId) {
            this.reusableToken = reusableToken;
            this.amount = amount;
            this.paymentId = paymentId;
            this.customerId = customerId;
        }

        public String getReusableToken() {
            return reusableToken;
        }

        public void setReusableToken(String reusableToken) {
            this.reusableToken = reusableToken;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getPaymentId() {
            return paymentId;
        }

        public void setPaymentId(String paymentId) {
            this.paymentId = paymentId;
        }

        public String getCustomerId() {
            return customerId;
        }

        public void setCustomerId(String customerId) {
            this.customerId = customerId;
        }
    }

    /**
     * Response DTO for recurring charges.
     */
    public static class RecurringChargeResponse {
        private boolean success;
        private String transactionId;
        private String message;
        private BigDecimal amount;

        public RecurringChargeResponse() {
        }

        public RecurringChargeResponse(boolean success, String transactionId, String message, BigDecimal amount) {
            this.success = success;
            this.transactionId = transactionId;
            this.message = message;
            this.amount = amount;
        }

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getTransactionId() {
            return transactionId;
        }

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }
}
