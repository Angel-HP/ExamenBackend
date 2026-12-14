package com.Transporte.transporte.order.records;

import com.Transporte.transporte.order.Order;
import com.Transporte.transporte.utils.Status;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderRecordReponse(
        UUID id,
        Status status,
        String origin,
        String destination,
        UUID driverId,
        String driverName,
        String pdfPath,
        String imagePath,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static OrderRecordReponse fromEntity(Order order){
        return new OrderRecordReponse(
                order.getId(),
                order.getStatus(),
                order.getOrigin(),
                order.getDestination(),
                order.getDriver() != null ? order.getDriver().getId() : null,
                order.getDriver() != null ? order.getDriver().getName() : null,
                order.getPdfPath(),
                order.getImagePath(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

}
