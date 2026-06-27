package com.splitkaro.repository;

import com.splitkaro.entity.SettlementRequest;
import com.splitkaro.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SettlementRequestRepository extends JpaRepository<SettlementRequest, Long> {

    List<SettlementRequest> findAllByReceiverAndStatus(
            User receiver,
            SettlementRequest.RequestStatus status
    );

    List<SettlementRequest> findAllByRequesterAndStatus(
            User requester,
            SettlementRequest.RequestStatus status
    );

    List<SettlementRequest> findAllByStatusAndExpiresAtBefore(
            SettlementRequest.RequestStatus status,
            LocalDateTime now
    );

    List<SettlementRequest> findAllByRequesterOrReceiverOrderByCreatedAtDesc(
            User requester,
            User receiver
    );
    List<SettlementRequest> findAllByReceiverAndStatusIn(User receiver, List<SettlementRequest.RequestStatus> statuses);
}