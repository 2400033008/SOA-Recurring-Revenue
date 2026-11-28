package com.recurringflex.subscription.dto;

public class SubscribeRequest {
    private Long userId;
    private Long planId;
    private boolean autoRenew = true;
    private String paymentMethod = "CREDIT_CARD";

    public SubscribeRequest() {}

    public SubscribeRequest(Long userId, Long planId, boolean autoRenew, String paymentMethod) {
        this.userId = userId;
        this.planId = planId;
        this.autoRenew = autoRenew;
        this.paymentMethod = paymentMethod;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }

    public boolean isAutoRenew() { return autoRenew; }
    public void setAutoRenew(boolean autoRenew) { this.autoRenew = autoRenew; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}
