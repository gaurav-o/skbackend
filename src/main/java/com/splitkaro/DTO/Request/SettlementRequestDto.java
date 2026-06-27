package com.splitkaro.DTO.Request;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter @Setter
public class SettlementRequestDto {
    private Long receiverId;
    private List<Long> participantIds;
}