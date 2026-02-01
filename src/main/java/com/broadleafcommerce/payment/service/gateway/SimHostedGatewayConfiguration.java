package com.broadleafcommerce.payment.service.gateway;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.broadleafcommerce.paymentgateway.domain.enums.DefaultTransactionTypes;
import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;
import com.broadleafcommerce.paymentgateway.domain.enums.TransactionType;
import com.broadleafcommerce.paymentgateway.service.PaymentGatewayConfiguration;

/**
 * PaymentGatewayConfiguration implementation for Simulated Hosted Gateway.
 * 
 * Per Broadleaf docs: "Implementations of this interface declare the supported
 * transaction types & features for the gateway."
 * 
 * This PoC supports ONLY:
 * - AUTHORIZE_AND_CAPTURE
 * - REFUND (full only)
 */
@Service("simHostedGatewayConfiguration")
public class SimHostedGatewayConfiguration implements PaymentGatewayConfiguration {

    @Override
    public PaymentGatewayType getGatewayType() {
        return SimHostedGatewayType.INSTANCE;
    }

    @Override
    public Set<TransactionType> getSupportedTransactionTypes() {
        Set<TransactionType> types = new HashSet<>();
        types.add(DefaultTransactionTypes.AUTHORIZE_AND_CAPTURE);
        types.add(DefaultTransactionTypes.REFUND);
        return types;
    }

    @Override
    public boolean isPerformAuthorizeAndCapture() {
        return true;
    }

    @Override
    public boolean handlesAuthorize() {
        return false;
    }

    @Override
    public boolean handlesCapture() {
        return false;
    }

    @Override
    public boolean handlesAuthorizeAndCapture() {
        return true;
    }

    @Override
    public boolean handlesReverseAuthorize() {
        return false;
    }

    @Override
    public boolean handlesRefund() {
        return true;
    }

    @Override
    public boolean handlesPartialCapture() {
        return false;
    }

    @Override
    public boolean handlesMultipleCapture() {
        return false;
    }

    @Override
    public boolean handlesMultipleRefund() {
        return false;
    }

    @Override
    public boolean handlesDetachedCredit() {
        return false;
    }
}
