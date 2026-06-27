package com.splitkaro.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "expense_participants")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExpenseParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_id")
    private Expense expense;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String unregisteredPhone;
    private String unregisteredName;

    @Column(nullable = false)
    private BigDecimal amountOwed;

    private boolean isSettled = false;
}