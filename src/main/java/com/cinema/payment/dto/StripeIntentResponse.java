package com.cinema.payment.dto;

import java.math.BigDecimal;

public record StripeIntentResponse(
        String paymentIntentId,
        String clientSecret,
        BigDecimal amount
) {
}
