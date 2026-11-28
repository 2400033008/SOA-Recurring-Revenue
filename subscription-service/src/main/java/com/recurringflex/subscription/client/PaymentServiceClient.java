package com.recurringflex.subscription.client;

import com.recurringflex.subscription.client.dto.PaymentRequest;
import com.recurringflex.subscription.client.dto.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * OpenFeign client discovering PAYMENT-SERVICE via Eureka Service Discovery
 */
@FeignClient(name = "payment-service")
public interface PaymentServiceClient {

    @PostMapping("/api/payments/charge")
    PaymentResponse chargePayment(@RequestBody PaymentRequest request);
}
