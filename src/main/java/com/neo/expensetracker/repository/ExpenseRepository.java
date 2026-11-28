package com.neo.expensetracker.repository;
import com.neo.expensetracker.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.*;
public interface ExpenseRepository extends JpaRepository<Expense,Long>{
 List<Expense> findByUser_IdOrderByExpenseDateDescIdDesc(Long userId);
 List<Expense> findByUser_IdAndExpenseDateBetweenOrderByExpenseDateDescIdDesc(Long userId,LocalDate start,LocalDate end);
 Optional<Expense> findByIdAndUser_Id(Long id,Long userId);
}
