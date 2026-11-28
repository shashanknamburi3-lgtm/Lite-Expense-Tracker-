package com.neo.expensetracker.service;
import com.neo.expensetracker.model.ExpenseUser;
import com.neo.expensetracker.repository.ExpenseUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
@Service public class ExpenseUserService {
 private final ExpenseUserRepository users;
 public ExpenseUserService(ExpenseUserRepository users){this.users=users;}
 @Transactional public ExpenseUser findOrCreate(String name,String email){String e=email.trim().toLowerCase(Locale.ROOT);return users.findByEmailIgnoreCase(e).orElseGet(()->users.save(new ExpenseUser(name.trim(),e)));}
 @Transactional(readOnly=true) public ExpenseUser get(Long id){return users.findById(id).orElseThrow(()->new IllegalArgumentException("Profile not found. Sign in again."));}
}
