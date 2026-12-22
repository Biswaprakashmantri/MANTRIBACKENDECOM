package com.ecommerce.project.controller;

import com.ecommerce.project.payload.RazorpayPaymentDto;
import com.ecommerce.project.payload.VerifyRequest;
import com.ecommerce.project.service.RazorpayService;
import com.razorpay.Order;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PaymentController {

    @Autowired
    RazorpayService razorpayService;

    // Create Razorpay Order
    @PostMapping("/order/razorpay/create")
    public ResponseEntity<?> createRazorpayOrder(
            @RequestBody RazorpayPaymentDto dto) {

        try {
            Order order = razorpayService.createOrder(dto);

            Map<String, Object> response = new HashMap<>();

            response.put("razorpayOrderId", order.get("id"));
            response.put("amount", order.get("amount"));
            response.put("currency", order.get("currency"));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Verify Razorpay Payment
    @PostMapping("/order/razorpay/verify")
    public ResponseEntity<?> verifyRazorpayPayment(
            @RequestBody VerifyRequest request) {

        try {
            boolean isValid = razorpayService.verifyPayment(
                    request.getRazorpayOrderId(),
                    request.getRazorpayPaymentId(),
                    request.getRazorpaySignature()
            );

            if (isValid) {
                return ResponseEntity.ok(
                        Map.of("status", "success"));
            }

            return ResponseEntity.badRequest()
                    .body(Map.of("status", "failed"));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}