package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LimitDtoRq {

    private long userId;

    private BigDecimal dailyLimit;

    private BigDecimal defaultLimit;
}
