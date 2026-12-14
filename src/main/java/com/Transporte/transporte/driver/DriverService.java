package com.Transporte.transporte.driver;

import com.Transporte.transporte.driver.records.DriverRecordReponse;
import com.Transporte.transporte.driver.records.DriverRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
@Transactional
@Service
public class DriverService {
    private final DriverRepository driverRepository;

    public Page<DriverRecordReponse> getAll(Pageable pageable){
        return driverRepository.findAll(pageable)
                .map(DriverRecordReponse::fromEntity);
    }

    public Page<DriverRecordReponse> getAllActive(Pageable pageable) {
        return driverRepository.findByActiveTrue(pageable)
                .map(DriverRecordReponse::fromEntity);
    }

    @Transactional
    public void createDriver(DriverRequest request){
        Driver driver = new Driver();
        driver.setName(request.name());
        driver.setLicenseNumber(request.licenseNumber());
        driver.setActive(request.active());

        Driver saveEntity = driverRepository.save(driver);
    }

    @Transactional
    public void updateDriver(UUID id, DriverRequest request){
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado al conductor"));

        if(request.name() != null) driver.setName(request.name());
        if(request.licenseNumber() != null) driver.setLicenseNumber(request.licenseNumber());
        if(request.active() != null) driver.setActive(request.active());

        driverRepository.save(driver);

    }

    @Transactional
    public void deleteDriver(UUID id){
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado al conductor"));
        driverRepository.delete(driver);
    }
}
