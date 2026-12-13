package com.Transporte.transporte.driver;

import com.Transporte.transporte.driver.records.DriverRecordReponse;
import com.Transporte.transporte.driver.records.DriverRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/driver")
public class DriverController {
    private final DriverService driverService;

    @GetMapping
    public ResponseEntity<Page<DriverRecordReponse>> getAll(
            @PageableDefault(size = 10, page = 0) Pageable pageable) {
        return ResponseEntity.ok(driverService.getAll(pageable));
    }

    @PostMapping
    public ResponseEntity<Void> createDriver(@RequestBody DriverRequest request){
        driverService.createDriver(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateDriver(@PathVariable UUID id, @RequestBody DriverRequest request){
        driverService.updateDriver(id, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDriver(@PathVariable UUID id) {
        driverService.deleteDriver(id);
        return ResponseEntity.noContent().build();
    }
}
