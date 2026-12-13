package com.Transporte.transporte.driver.records;

import com.Transporte.transporte.driver.Driver;

import java.util.UUID;

public record DriverRecordReponse(
        UUID id,
        String name,
        String licenseNumber,
        Boolean active
) {
    public static DriverRecordReponse fromEntity(Driver driver){
        return new DriverRecordReponse(
                driver.getId(),
                driver.getName(),
                driver.getLicenseNumber(),
                driver.getActive()
        );
    }
}
