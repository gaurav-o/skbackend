package com.splitkaro.repository;

import com.splitkaro.entity.Expense;
import com.splitkaro.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByPayerOrderByCreatedAtDesc(User payer);
}