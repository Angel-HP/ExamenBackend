package com.Transporte.transporte.order;

import com.Transporte.transporte.utils.Status;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@Entity
@Table(name = "TBL_ORDER")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "id")
    @SequenceGenerator(name = "id", sequenceName = "SEQ_ORDER_ID", allocationSize = 1)
    @Column(name = "PN_ID", insertable = false, updatable = false)
    private Integer id;

    @Column(name = "S_STATUS", nullable = false)
    private Status status;

    @Column(name = "S_ORIGIN", nullable = false)
    private String origin;

    @Column(name = "S_DESTINATION", nullable = false)
    private String destination;

    @Column(name = "T_CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "T_UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

}
