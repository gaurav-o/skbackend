package com.splitkaro.controller;

import com.splitkaro.DTO.Request.SettlementRequestDto;
import com.splitkaro.DTO.Response.SettlementHistoryResponse;
import com.splitkaro.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settlement")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService settlementService;

    @PostMapping("/request")
    public ResponseEntity<Void> sendRequest(
            @RequestBody SettlementRequestDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        settlementService.sendSettlementRequest(dto, userDetails.getUsername());

        return ResponseEntity.ok().build();
    }

    @PostMapping("/approve/{requestId}")
    public ResponseEntity<Void> approveRequest(
            @PathVariable Long requestId,
            @AuthenticationPrincipal UserDetails userDetails) {

        settlementService.approveSettlement(requestId, userDetails.getUsername());

        return ResponseEntity.ok().build();
    }

    @GetMapping("/history")
    public ResponseEntity<List<SettlementHistoryResponse>> getHistory(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                settlementService.getSettlementHistory(userDetails.getUsername())
        );
    }
    @PostMapping("/decline/{requestId}")
    public ResponseEntity<Void> declineSettlement(
            @PathVariable Long requestId,
            @AuthenticationPrincipal UserDetails userDetails) {
        settlementService.declineSettlement(requestId, userDetails.getUsername());
        return ResponseEntity.ok().build();
    }
    @GetMapping("/{requestId}")
    public ResponseEntity<SettlementHistoryResponse> getSettlementById(
            @PathVariable Long requestId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                settlementService.getSettlementById(requestId, userDetails.getUsername())
        );
    }
}