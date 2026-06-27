package com.splitkaro.repository;

import com.splitkaro.entity.ExpenseParticipant;
import com.splitkaro.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface ExpenseParticipantRepository extends JpaRepository<ExpenseParticipant, Long> {

    List<ExpenseParticipant> findAllByUserAndIsSettledFalseOrderByExpenseCreatedAtDesc(User user);

    List<ExpenseParticipant> findAllByUserAndIsSettledTrue(User user);

    List<ExpenseParticipant> findAllByUnregisteredPhone(String phone);

    @Query("SELECT COALESCE(SUM(ep.amountOwed), 0) FROM ExpenseParticipant ep WHERE ep.user = :user AND ep.isSettled = false")
    BigDecimal getTotalOwedByUser(@Param("user") User user);

    @Query("SELECT COALESCE(SUM(ep.amountOwed), 0) FROM ExpenseParticipant ep WHERE ep.expense.payer = :user AND ep.isSettled = false AND (ep.user IS NULL OR ep.user != :user)")
    BigDecimal getTotalOwedToUser(@Param("user") User user);
}