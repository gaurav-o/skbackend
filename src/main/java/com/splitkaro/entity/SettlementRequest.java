package com.splitkaro.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "settlement_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SettlementRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id")
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id")
    private User receiver;

    @ElementCollection
    @CollectionTable(name = "settlement_participant_ids",
            joinColumns = @JoinColumn(name = "settlement_request_id"))
    @Column(name = "participant_id")
    private List<Long> participantIds;

    @Enumerated(EnumType.STRING)
    private RequestStatus status = RequestStatus.PENDING;

    @CreationTimestamp
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt = LocalDateTime.now().plusDays(7);

    public enum RequestStatus {
        PENDING, APPROVED, DECLINED, EXPIRED
    }
}