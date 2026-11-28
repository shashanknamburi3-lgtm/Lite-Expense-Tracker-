package com.neo.expensetracker.repository;
import com.neo.expensetracker.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CategoryRepository extends JpaRepository<Category,Long>{}
