package com.Transporte.transporte.order.records;

import com.Transporte.transporte.utils.Status;

import java.time.LocalDateTime;

public record OrderRequest(
        Integer id,
        Status status,
        String origin,
        String destination,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
