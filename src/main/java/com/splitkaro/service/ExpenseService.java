package com.splitkaro.service;

import com.splitkaro.DTO.Request.ExpenseRequest;
import com.splitkaro.DTO.Response.BalanceResponse;
import com.splitkaro.DTO.Response.ExpenseResponse;
import com.splitkaro.entity.Expense;
import com.splitkaro.entity.ExpenseParticipant;
import com.splitkaro.entity.User;
import com.splitkaro.repository.ExpenseParticipantRepository;
import com.splitkaro.repository.ExpenseRepository;
import com.splitkaro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseParticipantRepository participantRepository;
    private final UserRepository userRepository;

    @Transactional
    public void createExpense(ExpenseRequest request, String payerPhone) {
        User payer = userRepository.findByPhone(payerPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Expense expense = Expense.builder()
                .payer(payer)
                .totalAmount(request.getTotalAmount())
                .reason(request.getReason())
                .build();

        expenseRepository.save(expense);

        List<ExpenseParticipant> participants = new ArrayList<>();
        int count = request.getParticipants().size();

        BigDecimal equalShare = request.getTotalAmount()
                .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);

        for (ExpenseRequest.ParticipantRequest p : request.getParticipants()) {
            BigDecimal amount = request.getSplitType() == ExpenseRequest.SplitType.EQUAL
                    ? equalShare : p.getCustomAmount();

            ExpenseParticipant participant = ExpenseParticipant.builder()
                    .expense(expense)
                    .amountOwed(amount)
                    .isSettled(false)
                    .build();

            if (p.getUserId() != null) {
                User user = userRepository.findById(p.getUserId())
                        .orElseThrow(() -> new RuntimeException("Participant not found"));
                participant.setUser(user);
            } else {
                participant.setUnregisteredPhone(p.getUnregisteredPhone());
                participant.setUnregisteredName(p.getUnregisteredName());
            }

            participants.add(participant);
        }

        participantRepository.saveAll(participants);
    }

    public List<ExpenseResponse> getIOwe(String phone) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        System.out.println("getIOwe called for: " + phone + " userId: " + user.getId());
        List<ExpenseParticipant> participants =
                participantRepository.findAllByUserAndIsSettledFalseOrderByExpenseCreatedAtDesc(user);

        return participants.stream().map(p -> {
            Expense e = p.getExpense();

            List<ExpenseResponse.ParticipantDetail> details = e.getParticipants().stream()
                    .map(ep -> new ExpenseResponse.ParticipantDetail(
                            ep.getUser() != null ? ep.getUser().getName() : ep.getUnregisteredName(),
                            ep.getUser() != null ? ep.getUser().getPhone() : ep.getUnregisteredPhone(),
                            ep.getAmountOwed(),
                            ep.isSettled(),
                            ep.getId()
                    )).toList();

            return new ExpenseResponse(
                    e.getId(),
                    e.getReason(),
                    e.getTotalAmount(),
                    p.getAmountOwed(),
                    e.getPayer().getName(),
                    e.getPayer().getId(),
                    p.isSettled(),
                    e.getCreatedAt(),
                    details,
                    p.getId()  // ← myParticipantId — YOUR record's ID
            );
        }).toList();
    }

    public List<ExpenseResponse> getOwedToMe(String phone) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Expense> expenses = expenseRepository.findAllByPayerOrderByCreatedAtDesc(user);

        return expenses.stream()
                .map(e -> {
                    List<ExpenseResponse.ParticipantDetail> details = e.getParticipants().stream()
                            .filter(p -> p.getUser() == null || !p.getUser().getId().equals(user.getId()))
                            .map(p -> new ExpenseResponse.ParticipantDetail(
                                    p.getUser() != null ? p.getUser().getName() : p.getUnregisteredName(),
                                    p.getUser() != null ? p.getUser().getPhone() : p.getUnregisteredPhone(),
                                    p.getAmountOwed(),
                                    p.isSettled(),
                                    p.getId()
                            )).toList();

                    return new ExpenseResponse(
                            e.getId(),
                            e.getReason(),
                            e.getTotalAmount(),
                            null,
                            e.getPayer().getName(),
                            e.getPayer().getId(),
                            false,
                            e.getCreatedAt(),
                            details,
                            null
                    );
                })
                .filter(er -> er.getParticipants().stream().anyMatch(p -> !p.isSettled()))
                .toList();
    }

    public BalanceResponse getBalance(String phone) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        BigDecimal iOwe = participantRepository.getTotalOwedByUser(user);
        BigDecimal owedToMe = participantRepository.getTotalOwedToUser(user);
        BigDecimal net = owedToMe.subtract(iOwe);

        return new BalanceResponse(iOwe, owedToMe, net);
    }
    public ExpenseResponse getExpenseById(Long id, String phone) {
        Expense e = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        List<ExpenseResponse.ParticipantDetail> details = e.getParticipants().stream()
                .map(p -> new ExpenseResponse.ParticipantDetail(
                        p.getUser() != null ? p.getUser().getName() : p.getUnregisteredName(),
                        p.getUser() != null ? p.getUser().getPhone() : p.getUnregisteredPhone(),
                        p.getAmountOwed(),
                        p.isSettled(),
                        p.getId()
                )).toList();

        return new ExpenseResponse(
                e.getId(),
                e.getReason(),
                e.getTotalAmount(),
                null,
                e.getPayer().getName(),
                e.getPayer().getId(),
                false,
                e.getCreatedAt(),
                details,
                null
        );
    }
}