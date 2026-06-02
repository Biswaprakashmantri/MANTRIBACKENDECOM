package com.ecommerce.project.payload;

import lombok.Data;

@Data
public class RazorpayPaymentDto {
    private Long amount;       // in paise
    private String currency;   // INR
    private String email;
    private String name;
    private String description;
}