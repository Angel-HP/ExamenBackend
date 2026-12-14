package com.Transporte.transporte.driver.records;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DriverRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String name,

        @NotBlank(message = "El número de licencia es obligatorio")
        String licenseNumber,

        @NotNull(message = "El estado activo es obligatorio")
        Boolean active
) {
}
