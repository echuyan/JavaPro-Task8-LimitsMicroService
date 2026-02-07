package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@jakarta.persistence.Entity
@Table(name = "user_limits")
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserLimitEntity {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "daily_limit", nullable = false, precision = 19, scale = 2)
    private BigDecimal dailyLimit;

    @Column(name = "default_daily_limit", nullable = false, precision = 19, scale = 2)
    private BigDecimal defaultDailyLimit;

    @Column(name = "updated", nullable = false)
    private Instant updated;


}
