package com.cinema.resale.dto;

import jakarta.validation.constraints.NotBlank;

public record BuyResaleRequest(@NotBlank String paymentMethodId) {
}
