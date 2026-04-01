package com.cinema.payment;

import com.cinema.common.exception.BusinessException;
import com.cinema.payment.dto.StripeIntentResponse;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StripePaymentService {

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    public StripeIntentResponse createPaymentIntent(BigDecimal amount, String currency, Map<String, String> metadata) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("amount", amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValue());
            params.put("currency", currency);
            params.put("automatic_payment_methods", Map.of("enabled", true));
            params.put("metadata", metadata);
            PaymentIntent intent = PaymentIntent.create(params);
            return new StripeIntentResponse(intent.getId(), intent.getClientSecret(), amount);
        } catch (StripeException exception) {
            throw new BusinessException("Stripe payment intent creation failed", HttpStatus.BAD_GATEWAY);
        }
    }

    public PaymentIntent retrievePaymentIntent(String paymentIntentId) {
        try {
            return PaymentIntent.retrieve(paymentIntentId);
        } catch (StripeException exception) {
            throw new BusinessException("Payment intent retrieval failed", HttpStatus.BAD_GATEWAY);
        }
    }

    public PaymentIntent chargeResale(BigDecimal amount, String currency, String paymentMethodId, Map<String, String> metadata) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("amount", amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValue());
            params.put("currency", currency);
            params.put("payment_method", paymentMethodId);
            params.put("confirm", true);
            params.put("metadata", metadata);
            return PaymentIntent.create(params);
        } catch (StripeException exception) {
            throw new BusinessException("Resale charge failed", HttpStatus.BAD_GATEWAY);
        }
    }

    public void refundHalf(String paymentIntentId, BigDecimal amount) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("payment_intent", paymentIntentId);
            params.put("amount", amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValue());
            Refund.create(params);
        } catch (StripeException exception) {
            throw new BusinessException("Refund failed", HttpStatus.BAD_GATEWAY);
        }
    }

    public Event parseWebhook(String payload, String signatureHeader) {
        try {
            return Webhook.constructEvent(payload, signatureHeader, webhookSecret);
        } catch (Exception exception) {
            throw new BusinessException("Invalid Stripe webhook signature", HttpStatus.BAD_REQUEST);
        }
    }
}
