
package com.ecommerce.project.service;

import com.ecommerce.project.payload.RazorpayPaymentDto;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.annotation.PostConstruct;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
@Transactional
public class RazorpayServiceImpl implements RazorpayService {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    private RazorpayClient client;

    @PostConstruct
    public void init() throws RazorpayException {
        this.client = new RazorpayClient(keyId, keySecret);
    }

    @Override
    public Order createOrder(RazorpayPaymentDto dto)
            throws RazorpayException {

        if (dto == null || dto.getAmount() == null
                || dto.getAmount() <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero paise"
            );
        }

        JSONObject options = new JSONObject();
        options.put("amount", dto.getAmount());
        options.put("currency", "INR");
        options.put(
                "receipt",
                "order_" + System.currentTimeMillis()
        );

        return client.orders.create(options);
    }

    @Override
    public boolean verifyPayment(
            String orderId,
            String paymentId,
            String signature
    ) throws Exception {

        if (orderId == null || orderId.isBlank()
                || paymentId == null || paymentId.isBlank()
                || signature == null || signature.isBlank()
                || keySecret == null || keySecret.isBlank()) {
            return false;
        }

        String data = orderId + "|" + paymentId;

        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec keySpec = new SecretKeySpec(
                keySecret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        mac.init(keySpec);

        byte[] hash = mac.doFinal(
                data.getBytes(StandardCharsets.UTF_8)
        );

        StringBuilder expectedSignature = new StringBuilder();

        for (byte b : hash) {
            expectedSignature.append(
                    String.format("%02x", b & 0xff)
            );
        }

        byte[] expectedBytes = expectedSignature.toString()
                .getBytes(StandardCharsets.UTF_8);

        byte[] actualBytes = signature
                .getBytes(StandardCharsets.UTF_8);

        return MessageDigest.isEqual(expectedBytes, actualBytes);
    }
}
