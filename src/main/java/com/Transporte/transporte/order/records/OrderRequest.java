package com.Transporte.transporte.order.records;

import com.Transporte.transporte.utils.Status;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record OrderRequest(
        Integer id,
        Status status,
        @NotBlank(message = "El origen es obligatorio")
        String origin,
        @NotBlank(message = "El destino es obligatorio")
        String destination,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
