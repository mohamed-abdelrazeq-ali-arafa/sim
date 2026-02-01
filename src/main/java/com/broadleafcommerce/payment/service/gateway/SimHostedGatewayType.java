package com.broadleafcommerce.payment.service.gateway;

import com.broadleafcommerce.paymentgateway.domain.enums.PaymentGatewayType;

/**
 * Gateway type identifier for the Simulated Hosted Payment Gateway.
 * 
 * Per Broadleaf docs: "When implementing the PaymentGatewayCommon interfaces, 
 * it's important to use a consistent gatewayType value."
 */
public class SimHostedGatewayType implements PaymentGatewayType {

    public static final String SIM_HOSTED_GATEWAY = "SIM_HOSTED_GATEWAY";
    
    public static final SimHostedGatewayType INSTANCE = new SimHostedGatewayType();

    @Override
    public String name() {
        return SIM_HOSTED_GATEWAY;
    }

    @Override
    public String getFriendlyName() {
        return "Simulated Hosted Gateway (TEST-ONLY)";
    }
}
