package com.recurringflex.payment.dto;

import java.math.BigDecimal;

public class PaymentRequest {
    private Long userId;
    private Long subscriptionId;
    private BigDecimal amount;
    private String currency = "USD";
    private String paymentMethod = "CREDIT_CARD";

    public PaymentRequest() {}

    public PaymentRequest(Long userId, Long subscriptionId, BigDecimal amount, String currency, String paymentMethod) {
        this.userId = userId;
        this.subscriptionId = subscriptionId;
        this.amount = amount;
        this.currency = currency != null ? currency : "USD";
        this.paymentMethod = paymentMethod != null ? paymentMethod : "CREDIT_CARD";
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getSubscriptionId() { return subscriptionId; }
    public void setSubscriptionId(Long subscriptionId) { this.subscriptionId = subscriptionId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}
