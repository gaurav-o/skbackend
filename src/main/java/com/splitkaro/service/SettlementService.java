package com.splitkaro.service;

import com.splitkaro.DTO.Request.SettlementRequestDto;
import com.splitkaro.DTO.Response.SettlementHistoryResponse;
import com.splitkaro.entity.*;
import com.splitkaro.entity.SettlementRequest.RequestStatus;
import com.splitkaro.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SettlementService {

    private final SettlementRequestRepository settlementRequestRepository;
    private final ExpenseParticipantRepository participantRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public void sendSettlementRequest(SettlementRequestDto dto, String requesterPhone) {

        User requester = userRepository.findByPhone(requesterPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User receiver = userRepository.findById(dto.getReceiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        SettlementRequest request = SettlementRequest.builder()
                .requester(requester)
                .receiver(receiver)
                .participantIds(dto.getParticipantIds())
                .status(RequestStatus.PENDING)
                .build();

        settlementRequestRepository.save(request);



        notificationService.createNotification(
                receiver,
                Notification.NotificationType.SETTLEMENT_REQUEST,
                requester.getName() + " has requested settlement",
                request.getId()
        );
    }

    @Transactional
    public void approveSettlement(Long requestId, String approverPhone) {

        SettlementRequest request = settlementRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        User approver = userRepository.findByPhone(approverPhone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!request.getReceiver().getId().equals(approver.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Request already processed");
        }

        List<ExpenseParticipant> participants =
                participantRepository.findAllById(request.getParticipantIds());

        participants.forEach(p -> p.setSettled(true));

        participantRepository.saveAll(participants);

        request.setStatus(RequestStatus.APPROVED);

        settlementRequestRepository.save(request);
        notificationService.markReadByReferenceId(requestId, approver);

        notificationService.createNotification(
                request.getRequester(),
                Notification.NotificationType.SETTLEMENT_APPROVED,
                approver.getName() + " approved your settlement request",
                request.getId()
        );
    }

    public List<SettlementHistoryResponse> getSettlementHistory(String phone) {

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<SettlementRequest> requested =
                settlementRequestRepository.findAllByRequesterAndStatus(
                        user, RequestStatus.APPROVED);

        // ← Include both PENDING and APPROVED for receiver
        List<SettlementRequest> received =
                settlementRequestRepository.findAllByReceiverAndStatusIn(
                        user, List.of(RequestStatus.APPROVED));

        List<SettlementHistoryResponse> result = new ArrayList<>();

        for (SettlementRequest request : requested) {
            List<ExpenseParticipant> participants =
                    participantRepository.findAllById(request.getParticipantIds());

            List<SettlementHistoryResponse.ExpenseItem> expenses = participants.stream()
                    .map(p -> SettlementHistoryResponse.ExpenseItem.builder()
                            .expenseId(p.getExpense().getId())
                            .reason(p.getExpense().getReason())
                            .amount(p.getAmountOwed())
                            .settled(p.isSettled())
                            .build())
                    .toList();

            BigDecimal total = expenses.stream()
                    .map(SettlementHistoryResponse.ExpenseItem::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            result.add(SettlementHistoryResponse.builder()
                    .requestId(request.getId())
                    .otherPersonName(request.getReceiver().getName())
                    .type("REQUESTED_BY_ME")
                    .totalAmount(total)
                    .createdAt(request.getCreatedAt())
                    .expenses(expenses)
                    .build());
        }

        for (SettlementRequest request : received) {
            List<ExpenseParticipant> participants =
                    participantRepository.findAllById(request.getParticipantIds());

            List<SettlementHistoryResponse.ExpenseItem> expenses = participants.stream()
                    .map(p -> SettlementHistoryResponse.ExpenseItem.builder()
                            .expenseId(p.getExpense().getId())
                            .reason(p.getExpense().getReason())
                            .amount(p.getAmountOwed())
                            .settled(p.isSettled())
                            .build())
                    .toList();

            BigDecimal total = expenses.stream()
                    .map(SettlementHistoryResponse.ExpenseItem::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            result.add(SettlementHistoryResponse.builder()
                    .requestId(request.getId())
                    .otherPersonName(request.getRequester().getName())
                    .type("APPROVED_BY_ME")
                    .totalAmount(total)
                    .createdAt(request.getCreatedAt())
                    .expenses(expenses)
                    .build());
        }

        return result;
    }

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void expireOldRequests() {

        List<SettlementRequest> expired =
                settlementRequestRepository
                        .findAllByStatusAndExpiresAtBefore(
                                RequestStatus.PENDING,
                                LocalDateTime.now()
                        );

        expired.forEach(r -> r.setStatus(RequestStatus.EXPIRED));

        settlementRequestRepository.saveAll(expired);
    }
    @Transactional
    public void declineSettlement(Long requestId, String declinerPhone) {
        SettlementRequest request = settlementRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        if (request.getStatus() != RequestStatus.PENDING) return;
        request.setStatus(RequestStatus.DECLINED);
        settlementRequestRepository.save(request);
        notificationService.markReadByReferenceId(requestId,
                userRepository.findByPhone(declinerPhone)
                        .orElseThrow(() -> new RuntimeException("User not found")));
    }
    public SettlementHistoryResponse getSettlementById(Long requestId, String phone) {
        SettlementRequest request = settlementRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Not found"));

        List<ExpenseParticipant> participants =
                participantRepository.findAllById(request.getParticipantIds());

        List<SettlementHistoryResponse.ExpenseItem> expenses = participants.stream()
                .map(p -> SettlementHistoryResponse.ExpenseItem.builder()
                        .expenseId(p.getExpense().getId())
                        .reason(p.getExpense().getReason())
                        .amount(p.getAmountOwed())
                        .settled(p.isSettled())
                        .build())
                .toList();

        BigDecimal total = expenses.stream()
                .map(SettlementHistoryResponse.ExpenseItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return SettlementHistoryResponse.builder()
                .requestId(request.getId())
                .otherPersonName(request.getRequester().getName())
                .type("APPROVED_BY_ME")
                .totalAmount(total)
                .createdAt(request.getCreatedAt())
                .expenses(expenses)
                .build();
    }
}