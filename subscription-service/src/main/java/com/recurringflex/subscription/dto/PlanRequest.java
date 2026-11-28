package com.recurringflex.subscription.dto;

import com.recurringflex.subscription.model.BillingPeriod;

import java.math.BigDecimal;

public class PlanRequest {
    private String name;
    private String description;
    private BigDecimal price;
    private BillingPeriod billingPeriod = BillingPeriod.MONTHLY;
    private int durationDays = 30;

    public PlanRequest() {}

    public PlanRequest(String name, String description, BigDecimal price, BillingPeriod billingPeriod, int durationDays) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.billingPeriod = billingPeriod != null ? billingPeriod : BillingPeriod.MONTHLY;
        this.durationDays = durationDays > 0 ? durationDays : 30;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BillingPeriod getBillingPeriod() { return billingPeriod; }
    public void setBillingPeriod(BillingPeriod billingPeriod) { this.billingPeriod = billingPeriod; }

    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }
}
