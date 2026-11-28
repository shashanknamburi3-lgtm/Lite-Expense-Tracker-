package com.neo.expensetracker.service;
import com.neo.expensetracker.model.ExpenseUser;
import com.neo.expensetracker.repository.ExpenseUserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
@Service public class ExpenseUserService {
 private final ExpenseUserRepository users; private final BCryptPasswordEncoder passwords;
 public ExpenseUserService(ExpenseUserRepository users,BCryptPasswordEncoder passwords){this.users=users;this.passwords=passwords;}
 @Transactional public ExpenseUser register(String name,String email,String password){String e=email.trim().toLowerCase(Locale.ROOT);if(users.existsByEmailIgnoreCase(e))throw new IllegalArgumentException("An account already exists for this email. Sign in or reset its password.");try{return users.saveAndFlush(new ExpenseUser(name.trim(),e,passwords.encode(password)));}catch(DataIntegrityViolationException ex){throw new IllegalArgumentException("An account already exists for this email. Sign in or reset its password.");}}
 @Transactional(readOnly=true) public java.util.Optional<ExpenseUser> authenticate(String email,String password){return users.findByEmailIgnoreCase(email.trim().toLowerCase(Locale.ROOT)).filter(u->u.getPasswordHash()!=null&&passwords.matches(password,u.getPasswordHash()));}
 @Transactional(readOnly=true) public java.util.Optional<ExpenseUser> findByEmail(String email){return users.findByEmailIgnoreCase(email.trim().toLowerCase(Locale.ROOT));}
 @Transactional(readOnly=true) public ExpenseUser get(Long id){return users.findById(id).orElseThrow(()->new IllegalArgumentException("Profile not found. Sign in again."));}
}
