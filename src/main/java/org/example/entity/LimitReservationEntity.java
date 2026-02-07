package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.example.helpers.ReservationStatus;

import java.math.BigDecimal;
import java.time.Instant;

@jakarta.persistence.Entity
@Table(name = "limit_reservations")
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LimitReservationEntity {

    @Id
    @Column(name = "reservation_id")
    private String reservationId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReservationStatus status;

    @Column(name = "created", nullable = false)
    private Instant created;

}
