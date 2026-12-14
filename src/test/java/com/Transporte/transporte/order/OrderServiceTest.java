package com.Transporte.transporte.order;

import com.Transporte.transporte.driver.Driver;
import com.Transporte.transporte.driver.DriverRepository;
import com.Transporte.transporte.exception.BusinessRuleException;
import com.Transporte.transporte.order.records.OrderRecordReponse;
import com.Transporte.transporte.order.records.OrderRequest;
import com.Transporte.transporte.utils.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;

    @Mock
    private DriverRepository driverRepository;

    @InjectMocks
    private OrderService orderService;

    private Order order;
    private Driver driver;

    @BeforeEach
    void setUp() {
        order = new Order();
        order.setId(UUID.randomUUID());
        order.setOrigin("CDMX");
        order.setDestination("Monterrey");
        order.setStatus(Status.CREATED);

        driver = new Driver();
        driver.setId(UUID.randomUUID());
        driver.setName("Carlos");
        driver.setLicenseNumber("LIC-999");
        driver.setActive(true);
    }

    @Test
    void createOrder_Success() {
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(UUID.randomUUID());
            return o;
        });

        OrderRecordReponse response = orderService.createOrder(new OrderRequest("Tlaxcala", "Puebla"));

        assertNotNull(response.id());
        assertEquals(Status.CREATED, response.status());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void changeStatus_ValidTransition_Success() {
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderRecordReponse response = orderService.changeStatus(order.getId(), Status.IN_TRANSIT);

        assertEquals(Status.IN_TRANSIT, response.status());
    }

    @Test
    void changeStatus_InvalidTransition_ThrowsException() {
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        assertThrows(BusinessRuleException.class,
                () -> orderService.changeStatus(order.getId(), Status.DELIVERED));
    }

    @Test
    void assignDriver_ActiveDriverAndCreatedOrder_Success() {
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(driverRepository.findById(driver.getId())).thenReturn(Optional.of(driver));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderRecordReponse response = orderService.assignDriver(order.getId(), driver.getId());

        assertEquals(driver.getId(), response.driverId());
    }

    @Test
    void assignDriver_InactiveDriver_ThrowsException() {
        driver.setActive(false);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(driverRepository.findById(driver.getId())).thenReturn(Optional.of(driver));

        assertThrows(BusinessRuleException.class,
                () -> orderService.assignDriver(order.getId(), driver.getId()));
    }
}
