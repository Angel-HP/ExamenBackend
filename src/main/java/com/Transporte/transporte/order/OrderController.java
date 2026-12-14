package com.Transporte.transporte.order;

import com.Transporte.transporte.order.records.OrderRecordReponse;
import com.Transporte.transporte.order.records.OrderRequest;
import com.Transporte.transporte.utils.Status;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/order")
public class OrderController {
    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<Page<OrderRecordReponse>> getAll(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination,
            @PageableDefault(size = 10, page = 0) Pageable pageable) {
        return ResponseEntity.ok(orderService.getAllFiltered(status, date, origin, destination, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderRecordReponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @PostMapping
    public ResponseEntity<OrderRecordReponse> createOrder(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderRecordReponse> changeStatus(
            @PathVariable UUID id,
            @RequestParam Status status) {
        return ResponseEntity.ok(orderService.changeStatus(id, status));
    }

    @PatchMapping("/{orderId}/assign-driver/{driverId}")
    public ResponseEntity<OrderRecordReponse> assignDriver(
            @PathVariable UUID orderId,
            @PathVariable UUID driverId) {
        return ResponseEntity.ok(orderService.assignDriver(orderId, driverId));
    }

    @PostMapping(value = "/{id}/upload-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OrderRecordReponse> uploadPdf(
            @PathVariable UUID id,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(orderService.attachFile(id, file, true));
    }

    @PostMapping(value = "/{id}/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OrderRecordReponse> uploadImage(
            @PathVariable UUID id,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(orderService.attachFile(id, file, false));
    }
}
