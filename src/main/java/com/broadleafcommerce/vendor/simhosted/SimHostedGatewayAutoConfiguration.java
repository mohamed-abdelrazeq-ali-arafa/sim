package com.broadleafcommerce.vendor.simhosted;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import com.broadleafcommerce.vendor.simhosted.service.SimHostedConfigurationProperties;

/**
 * Auto-configuration for the Simulated Hosted Payment Gateway.
 * 
 * Per Broadleaf docs: "Once the necessary interfaces have been implemented and
 * their Spring beans have been registered, then you'll simply need to add the
 * module's Maven dependency to your PaymentTransactionServices project."
 * 
 * NOTE: For Spring Boot 2.x, we use @Configuration + spring.factories
 * instead of @AutoConfiguration (which is Spring Boot 3.x only).
 */
@Configuration
@EnableConfigurationProperties(SimHostedConfigurationProperties.class)
@ComponentScan(basePackages = {
        "com.broadleafcommerce.payment.service.gateway",
        "com.broadleafcommerce.vendor.simhosted"
})
public class SimHostedGatewayAutoConfiguration {
    // Auto-configuration picks up all @Service and @Controller beans via
    // ComponentScan
}
