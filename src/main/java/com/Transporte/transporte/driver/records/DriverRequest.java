package com.Transporte.transporte.driver.records;

import java.util.UUID;

public record DriverRequest(
        UUID id,
        String name,
        String licenseNumber,
        Boolean active
) {
}
