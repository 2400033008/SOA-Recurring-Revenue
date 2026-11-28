package com.recurringflex.payment.dto;

import com.recurringflex.payment.model.PaymentStatus;
import com.recurringflex.payment.model.PaymentTransaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse {
    private String transactionReference;
    private Long userId;
    private Long subscriptionId;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private String paymentMethod;
    private String message;
    private LocalDateTime timestamp;

    public PaymentResponse() {}

    public PaymentResponse(PaymentTransaction tx) {
        this.transactionReference = tx.getTransactionReference();
        this.userId = tx.getUserId();
        this.subscriptionId = tx.getSubscriptionId();
        this.amount = tx.getAmount();
        this.currency = tx.getCurrency();
        this.status = tx.getStatus();
        this.paymentMethod = tx.getPaymentMethod();
        this.message = tx.getMessage();
        this.timestamp = tx.getTimestamp();
    }

    public String getTransactionReference() { return transactionReference; }
    public Long getUserId() { return userId; }
    public Long getSubscriptionId() { return subscriptionId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public PaymentStatus getStatus() { return status; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getMessage() { return message; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
