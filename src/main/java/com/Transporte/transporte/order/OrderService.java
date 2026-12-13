package com.Transporte.transporte.order;

import com.Transporte.transporte.order.records.OrderRecordReponse;
import com.Transporte.transporte.order.records.OrderRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Slf4j
@Transactional
@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public Page<OrderRecordReponse> getAll(Pageable pageable){
        return orderRepository.findAll(pageable)
                .map(OrderRecordReponse::fromEntity);
    }

    @Transactional
    public void createOrder(OrderRequest request){
        Order order = new Order();
        order.setStatus(request.status());
        order.setOrigin(request.origin());
        order.setDestination(request.destination());
        LocalDateTime now = LocalDateTime.now();
        order.setCreatedAt(request.createdAt());
        order.setUpdatedAt(request.updatedAt());

        Order savedEntity = orderRepository.save(order);
    }

    @Transactional
    public void updateOrde(Integer id, OrderRequest request){
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado la orden"));

        if(request.status() != null) order.setStatus(request.status());
        if(request.origin() != null) order.setOrigin(request.origin());
        if(request.destination() != null) order.setDestination(request.destination());
        order.setUpdatedAt(LocalDateTime.now());

        orderRepository.save(order);

    }

    @Transactional
    public void deleteOrder(Integer id){
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se ha encontrado la orden"));
        orderRepository.delete(order);
    }

}
