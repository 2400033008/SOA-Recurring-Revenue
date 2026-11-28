package com.recurringflex.payment.service;

import com.recurringflex.payment.dto.PaymentRequest;
import com.recurringflex.payment.dto.PaymentResponse;
import com.recurringflex.payment.model.PaymentStatus;
import com.recurringflex.payment.model.PaymentTransaction;
import com.recurringflex.payment.repository.PaymentTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    @Autowired
    private PaymentTransactionRepository transactionRepository;

    public PaymentResponse processPayment(PaymentRequest request) {
        String txRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Mock payment logic: successful if amount > 0
        PaymentStatus status = (request.getAmount() != null && request.getAmount().signum() > 0)
                ? PaymentStatus.SUCCESS
                : PaymentStatus.FAILED;

        String message = (status == PaymentStatus.SUCCESS)
                ? "Payment authorized and captured successfully"
                : "Payment authorization failed due to invalid amount";

        PaymentTransaction tx = new PaymentTransaction(
                txRef,
                request.getUserId(),
                request.getSubscriptionId(),
                request.getAmount(),
                request.getCurrency(),
                status,
                request.getPaymentMethod(),
                message
        );

        PaymentTransaction savedTx = transactionRepository.save(tx);
        return new PaymentResponse(savedTx);
    }

    public List<PaymentResponse> getTransactionsByUserId(Long userId) {
        return transactionRepository.findByUserId(userId).stream()
                .map(PaymentResponse::new)
                .collect(Collectors.toList());
    }

    public List<PaymentResponse> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(PaymentResponse::new)
                .collect(Collectors.toList());
    }
}
