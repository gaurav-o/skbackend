package com.splitkaro.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class BalanceResponse {
    private BigDecimal totalIOwe;
    private BigDecimal totalOwedToMe;
    private BigDecimal netBalance; // positive = owed to you, negative = you owe
}