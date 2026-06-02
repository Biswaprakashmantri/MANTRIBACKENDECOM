package com.ecommerce.project.service;

import com.ecommerce.project.payload.RazorpayPaymentDto;
import com.razorpay.Order;
import com.razorpay.RazorpayException;

public interface RazorpayService {
    Order createOrder(RazorpayPaymentDto dto) throws RazorpayException;
    boolean verifyPayment(String orderId, String paymentId, String signature) throws Exception;
}