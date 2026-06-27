package com.splitkaro.DTO.Request;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

@Getter @Setter
public class ExpenseRequest {
    private BigDecimal totalAmount;
    private String reason;
    private SplitType splitType;
    private List<ParticipantRequest> participants;

    public enum SplitType {
        EQUAL, CUSTOM
    }

    @Getter @Setter
    public static class ParticipantRequest {
        private Long userId;                // null if unregistered
        private String unregisteredPhone;   // null if registered
        private String unregisteredName;    // null if registered
        private BigDecimal customAmount;    // null if EQUAL split
    }
}