package com.splitkaro.controller;

import com.splitkaro.DTO.Request.ExpenseRequest;
import com.splitkaro.DTO.Response.BalanceResponse;
import com.splitkaro.DTO.Response.ExpenseResponse;
import com.splitkaro.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/expense")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping("/create")
    public ResponseEntity<Void> createExpense(
            @RequestBody ExpenseRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        expenseService.createExpense(request, userDetails.getUsername());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/i-owe")
    public ResponseEntity<List<ExpenseResponse>> getIOwe(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(expenseService.getIOwe(userDetails.getUsername()));
    }

    @GetMapping("/owed-to-me")
    public ResponseEntity<List<ExpenseResponse>> getOwedToMe(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(expenseService.getOwedToMe(userDetails.getUsername()));
    }

    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> getBalance(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(expenseService.getBalance(userDetails.getUsername()));
    }

    // ← NEW
    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponse> getExpenseById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(expenseService.getExpenseById(id, userDetails.getUsername()));
    }
}