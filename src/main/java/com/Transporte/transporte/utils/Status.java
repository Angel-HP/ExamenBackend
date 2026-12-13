package com.Transporte.transporte.utils;

import lombok.Getter;

@Getter
public enum Status {
    CREATED,
    IN_TRANSIT,
    DELIVERED,
    CANCELLED
}
