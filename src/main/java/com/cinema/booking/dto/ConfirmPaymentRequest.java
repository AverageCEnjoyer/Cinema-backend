package com.cinema.booking.dto;

import jakarta.validation.constraints.NotBlank;

public record ConfirmPaymentRequest(@NotBlank String paymentIntentId) {
}
