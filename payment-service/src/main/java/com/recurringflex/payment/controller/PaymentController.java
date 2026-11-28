package com.recurringflex.payment.controller;

import com.recurringflex.payment.dto.PaymentRequest;
import com.recurringflex.payment.dto.PaymentResponse;
import com.recurringflex.payment.model.PaymentStatus;
import com.recurringflex.payment.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/charge")
    public ResponseEntity<PaymentResponse> chargePayment(@RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        if (response.getStatus() == PaymentStatus.SUCCESS) {
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else {
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(response);
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentResponse>> getTransactionsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getTransactionsByUserId(userId));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<PaymentResponse>> getAllTransactions() {
        return ResponseEntity.ok(paymentService.getAllTransactions());
    }
}
