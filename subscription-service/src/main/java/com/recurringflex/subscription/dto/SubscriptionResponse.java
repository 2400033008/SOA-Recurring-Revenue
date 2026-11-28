package com.recurringflex.subscription.dto;

import com.recurringflex.subscription.model.Subscription;
import com.recurringflex.subscription.model.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SubscriptionResponse {
    private Long id;
    private Long userId;
    private Long planId;
    private String planName;
    private BigDecimal price;
    private SubscriptionStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean autoRenew;
    private String lastTransactionReference;
    private String message;

    public SubscriptionResponse() {}

    public SubscriptionResponse(Subscription sub, String message) {
        this.id = sub.getId();
        this.userId = sub.getUserId();
        this.planId = sub.getPlanId();
        this.planName = sub.getPlanName();
        this.price = sub.getPrice();
        this.status = sub.getStatus();
        this.startDate = sub.getStartDate();
        this.endDate = sub.getEndDate();
        this.autoRenew = sub.isAutoRenew();
        this.lastTransactionReference = sub.getLastTransactionReference();
        this.message = message;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getPlanId() { return planId; }
    public String getPlanName() { return planName; }
    public BigDecimal getPrice() { return price; }
    public SubscriptionStatus getStatus() { return status; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public boolean isAutoRenew() { return autoRenew; }
    public String getLastTransactionReference() { return lastTransactionReference; }
    public String getMessage() { return message; }
}
