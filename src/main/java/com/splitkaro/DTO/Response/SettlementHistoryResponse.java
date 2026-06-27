package com.splitkaro.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettlementHistoryResponse {

    private Long requestId;
    private String otherPersonName;

    // "REQUESTED_BY_ME" → you sent the request (you owe them)
    // "APPROVED_BY_ME"  → you approved (they owed you)
    private String type;

    private BigDecimal totalAmount; // sum of all expense amounts in this settlement
    private LocalDateTime createdAt;
    private List<ExpenseItem> expenses;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExpenseItem {
        private Long expenseId;
        private String reason;
        private BigDecimal amount;
        private boolean settled;
    }
}