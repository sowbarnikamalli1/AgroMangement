package com.agro.equipmentrental.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;


@Getter
@Setter
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal amount;


    private LocalDateTime paymentDate;


    @Column(nullable = false)
    private String status;


    @OneToOne
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;
}
