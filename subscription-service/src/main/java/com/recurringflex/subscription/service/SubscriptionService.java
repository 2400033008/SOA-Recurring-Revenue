package com.recurringflex.subscription.service;

import com.recurringflex.subscription.client.PaymentServiceClient;
import com.recurringflex.subscription.client.dto.PaymentRequest;
import com.recurringflex.subscription.client.dto.PaymentResponse;
import com.recurringflex.subscription.dto.PlanRequest;
import com.recurringflex.subscription.dto.SubscribeRequest;
import com.recurringflex.subscription.dto.SubscriptionResponse;
import com.recurringflex.subscription.model.Subscription;
import com.recurringflex.subscription.model.SubscriptionPlan;
import com.recurringflex.subscription.model.SubscriptionStatus;
import com.recurringflex.subscription.repository.SubscriptionPlanRepository;
import com.recurringflex.subscription.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SubscriptionService {

    @Autowired
    private SubscriptionPlanRepository planRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private PaymentServiceClient paymentServiceClient;

    // --- Subscription Plan Operations ---

    public SubscriptionPlan createPlan(PlanRequest request) {
        if (planRepository.findByName(request.getName()).isPresent()) {
            throw new IllegalArgumentException("Plan with name '" + request.getName() + "' already exists");
        }

        SubscriptionPlan plan = new SubscriptionPlan(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getBillingPeriod(),
                request.getDurationDays()
        );
        return planRepository.save(plan);
    }

    public List<SubscriptionPlan> getAllActivePlans() {
        return planRepository.findByActiveTrue();
    }

    public SubscriptionPlan getPlanById(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Subscription plan not found with id: " + id));
    }

    // --- Subscription Lifecycle Operations ---

    @Transactional
    public SubscriptionResponse subscribe(SubscribeRequest request) {
        SubscriptionPlan plan = getPlanById(request.getPlanId());

        // Create subscription entity
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endDate = now.plusDays(plan.getDurationDays());

        Subscription subscription = new Subscription();
        subscription.setUserId(request.getUserId());
        subscription.setPlanId(plan.getId());
        subscription.setPlanName(plan.getName());
        subscription.setPrice(plan.getPrice());
        subscription.setStartDate(now);
        subscription.setEndDate(endDate);
        subscription.setAutoRenew(request.isAutoRenew());
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        // Save initially to generate subscription ID
        Subscription saved = subscriptionRepository.save(subscription);

        // Coordinate payment authorization with Mock Payment Service
        try {
            PaymentRequest payReq = new PaymentRequest(
                    request.getUserId(),
                    saved.getId(),
                    plan.getPrice(),
                    "USD",
                    request.getPaymentMethod()
            );
            PaymentResponse payRes = paymentServiceClient.chargePayment(payReq);

            if ("SUCCESS".equalsIgnoreCase(payRes.getStatus())) {
                saved.setLastTransactionReference(payRes.getTransactionReference());
                subscriptionRepository.save(saved);
                return new SubscriptionResponse(saved, "Subscription activated successfully. Payment authorized.");
            } else {
                saved.setStatus(SubscriptionStatus.EXPIRED);
                subscriptionRepository.save(saved);
                return new SubscriptionResponse(saved, "Payment authorization failed. Subscription marked as EXPIRED.");
            }
        } catch (Exception e) {
            // Fallback for resilient mock execution
            saved.setLastTransactionReference("OFFLINE-MOCK-AUTH");
            subscriptionRepository.save(saved);
            return new SubscriptionResponse(saved, "Subscription activated (Payment service offline, mock authorized).");
        }
    }

    @Transactional
    public SubscriptionResponse renewSubscription(Long subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found: " + subscriptionId));

        SubscriptionPlan plan = getPlanById(subscription.getPlanId());

        // Process renewal charge
        try {
            PaymentRequest payReq = new PaymentRequest(
                    subscription.getUserId(),
                    subscription.getId(),
                    plan.getPrice(),
                    "USD",
                    "CREDIT_CARD"
            );
            PaymentResponse payRes = paymentServiceClient.chargePayment(payReq);

            if ("SUCCESS".equalsIgnoreCase(payRes.getStatus())) {
                LocalDateTime newStart = subscription.getEndDate().isAfter(LocalDateTime.now())
                        ? subscription.getEndDate()
                        : LocalDateTime.now();
                subscription.setStartDate(newStart);
                subscription.setEndDate(newStart.plusDays(plan.getDurationDays()));
                subscription.setStatus(SubscriptionStatus.ACTIVE);
                subscription.setLastTransactionReference(payRes.getTransactionReference());
                Subscription updated = subscriptionRepository.save(subscription);
                return new SubscriptionResponse(updated, "Subscription renewed successfully.");
            } else {
                return new SubscriptionResponse(subscription, "Subscription renewal failed: payment declined.");
            }
        } catch (Exception e) {
            subscription.setEndDate(subscription.getEndDate().plusDays(plan.getDurationDays()));
            subscription.setStatus(SubscriptionStatus.ACTIVE);
            Subscription updated = subscriptionRepository.save(subscription);
            return new SubscriptionResponse(updated, "Subscription renewed (offline fallback).");
        }
    }

    @Transactional
    public SubscriptionResponse cancelSubscription(Long subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found: " + subscriptionId));

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setAutoRenew(false);
        Subscription updated = subscriptionRepository.save(subscription);

        return new SubscriptionResponse(updated, "Subscription has been cancelled.");
    }

    public List<SubscriptionResponse> getSubscriptionsByUser(Long userId) {
        return subscriptionRepository.findByUserId(userId).stream()
                .map(sub -> new SubscriptionResponse(sub, "Status: " + sub.getStatus()))
                .collect(Collectors.toList());
    }

    public SubscriptionResponse getSubscriptionById(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found: " + id));
        return new SubscriptionResponse(subscription, "Status: " + subscription.getStatus());
    }

    @Transactional
    public int checkAndExpirePastDueSubscriptions() {
        LocalDateTime now = LocalDateTime.now();
        List<Subscription> pastDue = subscriptionRepository.findByStatusAndEndDateBefore(SubscriptionStatus.ACTIVE, now);

        int count = 0;
        for (Subscription sub : pastDue) {
            if (sub.isAutoRenew()) {
                renewSubscription(sub.getId());
            } else {
                sub.setStatus(SubscriptionStatus.EXPIRED);
                subscriptionRepository.save(sub);
            }
            count++;
        }
        return count;
    }
}
