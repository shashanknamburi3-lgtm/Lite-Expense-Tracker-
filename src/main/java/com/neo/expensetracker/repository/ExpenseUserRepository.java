package com.neo.expensetracker.repository;
import com.neo.expensetracker.model.ExpenseUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ExpenseUserRepository extends JpaRepository<ExpenseUser,Long>{Optional<ExpenseUser> findByEmailIgnoreCase(String email);boolean existsByEmailIgnoreCase(String email);}
