package com.Transporte.transporte.driver;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Data
@Entity
@Table(name = "TBL_DRIVER")
public class Driver {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "PN_ID")
    private UUID id;

    @Column(name = "S_NAME", nullable = false)
    private String name;

    @Column(name = "S_LICENSE_NUMBER", nullable = false)
    private String licenseNumber;

    @Column(name = "B_ACTIVE", nullable = false)
    private Boolean active;
}
