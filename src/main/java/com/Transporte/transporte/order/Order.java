package com.Transporte.transporte.order;

import com.Transporte.transporte.driver.Driver;
import com.Transporte.transporte.utils.Status;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;


@Data
@Entity
@Table(name = "TBL_ORDER")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PN_ID")
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "S_STATUS", nullable = false)
    private Status status;

    @Column(name = "S_ORIGIN", nullable = false)
    private String origin;

    @Column(name = "S_DESTINATION", nullable = false)
    private String destination;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FN_DRIVER_ID")
    private Driver driver;

    @Column(name = "S_PDF_PATH")
    private String pdfPath;

    @Column(name = "S_IMAGE_PATH")
    private String imagePath;

    @Column(name = "T_CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "T_UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

}
