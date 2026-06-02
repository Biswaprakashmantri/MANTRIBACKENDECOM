package com.ecommerce.project.payload;

import lombok.Data;

@Data
public class VerifyRequest {
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;
}