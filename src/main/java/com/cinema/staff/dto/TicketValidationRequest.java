package com.cinema.staff.dto;

import jakarta.validation.constraints.NotBlank;

public record TicketValidationRequest(@NotBlank String qrCodeBase64) {
}
