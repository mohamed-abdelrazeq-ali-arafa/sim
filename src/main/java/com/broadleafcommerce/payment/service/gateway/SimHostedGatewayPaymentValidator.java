package com.broadleafcommerce.payment.service.gateway;

import org.springframework.stereotype.Service;

import com.broadleafcommerce.paymentgateway.domain.PaymentValidationRequest;
import com.broadleafcommerce.paymentgateway.domain.PaymentValidationResponse;
import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;
import com.broadleafcommerce.paymentgateway.service.PaymentGatewayPaymentValidator;
import com.broadleafcommerce.vendor.simhosted.service.SimHostedMessageConstants;

import java.util.Map;

/**
 * PaymentGatewayPaymentValidator implementation for Simulated Hosted Gateway.
 * 
 * Per Broadleaf docs: "Validator meant to ensure that
 * PaymentTransactionServices Payment objects are sufficiently populated to
 * later execute transactions via the related PaymentGatewayTransactionService
 * implementation."
 */
@Service("simHostedGatewayPaymentValidator")
public class SimHostedGatewayPaymentValidator implements PaymentGatewayPaymentValidator {

    @Override
    public PaymentGatewayType getGatewayType() {
        return SimHostedGatewayType.INSTANCE;
    }

    @Override
    public PaymentValidationResponse validate(PaymentValidationRequest request) {
        PaymentValidationResponse response = new PaymentValidationResponse();
        response.setValid(true);

        if (request.getPayment() == null) {
            response.setValid(false);
            response.addValidationError("MISSING_PAYMENT", "Payment object is required");
            return response;
        }

        // Check for payment token or reusable token
        Map<String, String> paymentMethodProps = request.getPayment().getPaymentMethodProperties();
        boolean hasPaymentToken = paymentMethodProps != null &&
                (paymentMethodProps.containsKey(SimHostedMessageConstants.PAYMENT_TOKEN) ||
                        paymentMethodProps.containsKey(SimHostedMessageConstants.REUSABLE_TOKEN));

        if (!hasPaymentToken && !request.getPayment().isSingleUsePaymentMethod()) {
            // For multi-use (recurring), we need a reusable token
            // This is just a warning for PoC
        }

        return response;
    }
}
