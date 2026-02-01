package com.broadleafcommerce.vendor.simhosted.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * In-memory storage for simulated transactions.
 * 
 * TEST-ONLY: Data is lost on restart. For PoC simplicity only.
 */
@Component
public class SimHostedTransactionStore {

    /**
     * Stores transaction records by gateway transaction ID.
     */
    private final Map<String, TransactionRecord> transactions = new ConcurrentHashMap<>();

    /**
     * Stores reusable payment tokens by token value.
     */
    private final Map<String, ReusableToken> reusableTokens = new ConcurrentHashMap<>();

    /**
     * Creates a new AUTHORIZE_AND_CAPTURE transaction.
     */
    public TransactionRecord createAuthorizeAndCapture(
            String paymentId,
            BigDecimal amount,
            String currency,
            String customerId) {

        String txnId = "SIM-TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        TransactionRecord record = new TransactionRecord(
                txnId, paymentId, "AUTHORIZE_AND_CAPTURE", amount, currency,
                customerId, Instant.now(), "SUCCESS", null);
        transactions.put(txnId, record);
        return record;
    }

    /**
     * Creates a refund for an existing transaction.
     * Returns null if transaction not found or already refunded.
     */
    public TransactionRecord createRefund(String originalTxnId, BigDecimal amount) {
        TransactionRecord original = transactions.get(originalTxnId);
        if (original == null) {
            return null;
        }
        if (original.getRefundId() != null) {
            return null;
        }

        String refundId = "SIM-REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        TransactionRecord refund = new TransactionRecord(
                refundId, original.getPaymentId(), "REFUND", amount, original.getCurrency(),
                original.getCustomerId(), Instant.now(), "SUCCESS", null);

        // Mark original as refunded
        TransactionRecord updated = new TransactionRecord(
                original.getTxnId(), original.getPaymentId(), original.getType(), original.getAmount(),
                original.getCurrency(), original.getCustomerId(), original.getTimestamp(),
                original.getStatus(), refundId);
        transactions.put(originalTxnId, updated);
        transactions.put(refundId, refund);

        return refund;
    }

    /**
     * Stores a reusable payment token.
     */
    public ReusableToken storeReusableToken(String customerId, String paymentMethodDisplay) {
        String tokenValue = "SIM-TOK-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        ReusableToken token = new ReusableToken(tokenValue, customerId, paymentMethodDisplay, Instant.now());
        reusableTokens.put(tokenValue, token);
        return token;
    }

    /**
     * Retrieves a reusable token.
     */
    public ReusableToken getReusableToken(String tokenValue) {
        return reusableTokens.get(tokenValue);
    }

    /**
     * Gets a transaction by ID.
     */
    public TransactionRecord getTransaction(String txnId) {
        return transactions.get(txnId);
    }

    // ========== Java 11 Compatible Classes (converted from Java 17 records) ==========

    /**
     * Transaction record storage class.
     */
    public static class TransactionRecord {
        private final String txnId;
        private final String paymentId;
        private final String type;
        private final BigDecimal amount;
        private final String currency;
        private final String customerId;
        private final Instant timestamp;
        private final String status;
        private final String refundId;

        public TransactionRecord(String txnId, String paymentId, String type, BigDecimal amount,
                                 String currency, String customerId, Instant timestamp,
                                 String status, String refundId) {
            this.txnId = txnId;
            this.paymentId = paymentId;
            this.type = type;
            this.amount = amount;
            this.currency = currency;
            this.customerId = customerId;
            this.timestamp = timestamp;
            this.status = status;
            this.refundId = refundId;
        }

        public String getTxnId() { return txnId; }
        public String getPaymentId() { return paymentId; }
        public String getType() { return type; }
        public BigDecimal getAmount() { return amount; }
        public String getCurrency() { return currency; }
        public String getCustomerId() { return customerId; }
        public Instant getTimestamp() { return timestamp; }
        public String getStatus() { return status; }
        public String getRefundId() { return refundId; }
    }

    /**
     * Reusable payment token storage class.
     */
    public static class ReusableToken {
        private final String tokenValue;
        private final String customerId;
        private final String paymentMethodDisplay;
        private final Instant createdAt;

        public ReusableToken(String tokenValue, String customerId, String paymentMethodDisplay, Instant createdAt) {
            this.tokenValue = tokenValue;
            this.customerId = customerId;
            this.paymentMethodDisplay = paymentMethodDisplay;
            this.createdAt = createdAt;
        }

        public String getTokenValue() { return tokenValue; }
        public String getCustomerId() { return customerId; }
        public String getPaymentMethodDisplay() { return paymentMethodDisplay; }
        public Instant getCreatedAt() { return createdAt; }
    }
}
