package com.splitkaro.DTO.Response;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
public class ExpenseResponse {
    private Long id;
    private String reason;
    private BigDecimal totalAmount;
    private BigDecimal myShare;
    private String payerName;
    private Long payerUserId;
    private boolean isSettled;
    private LocalDateTime createdAt;
    private List<ParticipantDetail> participants;
    private Long myParticipantId;

    public ExpenseResponse(Long id, String reason, BigDecimal totalAmount,
                           BigDecimal myShare, String payerName, Long payerUserId,
                           boolean isSettled, LocalDateTime createdAt,
                           List<ParticipantDetail> participants, Long myParticipantId) {
        this.id = id;
        this.reason = reason;
        this.totalAmount = totalAmount;
        this.myShare = myShare;
        this.payerName = payerName;
        this.payerUserId = payerUserId;
        this.isSettled = isSettled;
        this.createdAt = createdAt;
        this.participants = participants;
        this.myParticipantId = myParticipantId;
    }

    @Getter
    public static class ParticipantDetail {
        private String name;
        private String phone;
        private BigDecimal amountOwed;
        private boolean isSettled;
        private Long participantId;

        public ParticipantDetail(String name, String phone, BigDecimal amountOwed,
                                 boolean isSettled, Long participantId) {
            this.name = name;
            this.phone = phone;
            this.amountOwed = amountOwed;
            this.isSettled = isSettled;
            this.participantId = participantId;
        }
    }
}