package com.Transporte.transporte.order;

import com.Transporte.transporte.driver.Driver;
import com.Transporte.transporte.driver.DriverRepository;
import com.Transporte.transporte.exception.BusinessRuleException;
import com.Transporte.transporte.exception.ResourceNotFoundException;
import com.Transporte.transporte.order.records.OrderRecordReponse;
import com.Transporte.transporte.order.records.OrderRequest;
import com.Transporte.transporte.utils.Status;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
@Transactional
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final DriverRepository driverRepository;
    private final Path uploadDir = Paths.get("uploads");

    public OrderRecordReponse getById(UUID id) {
        log.info("Consultando orden con ID: {}", id);
        return orderRepository.findById(id)
                .map(OrderRecordReponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + id));
    }

    public Page<OrderRecordReponse> getAllFiltered(Status status, LocalDate date, String origin, String destination, Pageable pageable) {
        log.info("Listando órdenes con filtros - status: {}, date: {}, origin: {}, destination: {}", status, date, origin, destination);
        Specification<Order> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (date != null) {
                predicates.add(cb.between(root.get("createdAt"), date.atStartOfDay(), date.atTime(23, 59, 59)));
            }
            if (origin != null && !origin.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("origin")), "%" + origin.toLowerCase() + "%"));
            }
            if (destination != null && !destination.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("destination")), "%" + destination.toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return orderRepository.findAll(spec, pageable).map(OrderRecordReponse::fromEntity);
    }

    public OrderRecordReponse createOrder(OrderRequest request) {
        log.info("Creando nueva orden de {} a {}", request.origin(), request.destination());
        Order order = new Order();
        order.setStatus(Status.CREATED);
        order.setOrigin(request.origin());
        order.setDestination(request.destination());
        LocalDateTime now = LocalDateTime.now();
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        Order saved = orderRepository.save(order);
        log.info("Orden creada exitosamente con ID: {}", saved.getId());
        return OrderRecordReponse.fromEntity(saved);
    }

    public OrderRecordReponse changeStatus(UUID id, Status newStatus) {
        log.info("Cambiando estado de orden {} a {}", id, newStatus);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + id));

        validateStatusTransition(order.getStatus(), newStatus);

        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());
        return OrderRecordReponse.fromEntity(orderRepository.save(order));
    }

    private void validateStatusTransition(Status current, Status next) {
        boolean isValid = switch (current) {
            case CREATED -> next == Status.IN_TRANSIT || next == Status.CANCELLED;
            case IN_TRANSIT -> next == Status.DELIVERED || next == Status.CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };
        if (!isValid) {
            throw new BusinessRuleException("Transición de estado inválida de " + current + " a " + next);
        }
    }

    public OrderRecordReponse assignDriver(UUID orderId, UUID driverId) {
        log.info("Asignando conductor {} a orden {}", driverId, orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + orderId));

        if (order.getStatus() != Status.CREATED) {
            throw new BusinessRuleException("Solo se puede asignar conductor a órdenes en estado CREATED");
        }

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Conductor no encontrado con ID: " + driverId));

        if (!Boolean.TRUE.equals(driver.getActive())) {
            throw new BusinessRuleException("El conductor seleccionado no está activo");
        }

        order.setDriver(driver);
        order.setUpdatedAt(LocalDateTime.now());
        return OrderRecordReponse.fromEntity(orderRepository.save(order));
    }

    public OrderRecordReponse attachFile(UUID orderId, MultipartFile file, boolean isPdf) {
        log.info("Adjuntando archivo (isPdf={}) a orden {}", isPdf, orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada con ID: " + orderId));

        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("El archivo no puede estar vacío");
        }

        String contentType = file.getContentType();
        if (isPdf) {
            if (!"application/pdf".equalsIgnoreCase(contentType)) {
                throw new BusinessRuleException("El archivo debe ser un PDF válido (.pdf)");
            }
        } else {
            if (!"image/png".equalsIgnoreCase(contentType) && !"image/jpeg".equalsIgnoreCase(contentType)) {
                throw new BusinessRuleException("La imagen debe ser formato .png o .jpg");
            }
        }

        try {
            if (!Files.exists(uploadDir)) Files.createDirectories(uploadDir);
            String fileName = orderId + "_" + UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path target = uploadDir.resolve(fileName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            if (isPdf) {
                order.setPdfPath(target.toString());
            } else {
                order.setImagePath(target.toString());
            }
            order.setUpdatedAt(LocalDateTime.now());
            return OrderRecordReponse.fromEntity(orderRepository.save(order));
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo en disco", e);
        }
    }

}
