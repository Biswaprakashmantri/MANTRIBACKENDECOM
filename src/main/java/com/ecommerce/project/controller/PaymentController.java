package com.ecommerce.project.controller;

import com.ecommerce.project.payload.RazorpayPaymentDto;
import com.ecommerce.project.payload.StripePaymentDto;
import com.ecommerce.project.payload.VerifyRequest;
import com.ecommerce.project.service.RazorpayService;
import com.ecommerce.project.service.StripeService;
import com.razorpay.Order;
import com.stripe.model.PaymentIntent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PaymentController {

    @Autowired
    StripeService stripeService;      // your existing service

    @Autowired
    RazorpayService razorpayService;  // new service

    // ── EXISTING STRIPE ENDPOINT (keep as is) ──
    @PostMapping("/order/stripe/create")
    public ResponseEntity<?> stripePayment(@RequestBody StripePaymentDto dto) {
        try {
            PaymentIntent intent = stripeService.paymentIntent(dto);
            return ResponseEntity.ok(Map.of("clientSecret", intent.getClientSecret()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── NEW RAZORPAY ENDPOINTS ──
    @PostMapping("/order/razorpay/create")
    public ResponseEntity<?> createRazorpayOrder(@RequestBody RazorpayPaymentDto dto) {
        try {
            Order order = razorpayService.createOrder(dto);
            Map<String, Object> response = new HashMap<>();
            response.put("razorpayOrderId", order.get("id"));
            response.put("amount", order.get("amount"));
            response.put("currency", order.get("currency"));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/order/razorpay/verify")
    public ResponseEntity<?> verifyRazorpayPayment(@RequestBody VerifyRequest request) {
        try {
            boolean isValid = razorpayService.verifyPayment(
                    request.getRazorpayOrderId(),
                    request.getRazorpayPaymentId(),
                    request.getRazorpaySignature()
            );
            if (isValid) {
                return ResponseEntity.ok(Map.of("status", "success"));
            }
            return ResponseEntity.badRequest().body(Map.of("status", "failed"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}