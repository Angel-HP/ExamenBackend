package com.Transporte.transporte.order.records;

import com.Transporte.transporte.order.Order;
import com.Transporte.transporte.utils.Status;

import java.time.LocalDateTime;

public record OrderRecordReponse(
         Integer id,
         Status status,
         String origin,
         String destination,
         LocalDateTime createdAt,
         LocalDateTime updatedAt
) {

    public static OrderRecordReponse fromEntity(Order order){
        return new OrderRecordReponse(
                order.getId(),
                order.getStatus(),
                order.getOrigin(),
                order.getDestination(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

}
