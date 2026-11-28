package com.neo.expensetracker.service;
import com.neo.expensetracker.model.*;
import com.neo.expensetracker.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Service public class ExpenseService {
 private final ExpenseRepository expenses; private final CategoryRepository categories; private final ExpenseUserService users;
 public ExpenseService(ExpenseRepository e,CategoryRepository c,ExpenseUserService u){expenses=e;categories=c;users=u;}
 @Transactional(readOnly=true) public List<Category> categories(){return categories.findAll(Sort.by("name"));}
 @Transactional(readOnly=true) public List<Expense> list(Long user,LocalDate start,LocalDate end){return start==null?expenses.findByUser_IdOrderByExpenseDateDescIdDesc(user):expenses.findByUser_IdAndExpenseDateBetweenOrderByExpenseDateDescIdDesc(user,start,end);}
 @Transactional(readOnly=true) public BigDecimal total(List<Expense> rows){return rows.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);}
 @Transactional(readOnly=true) public Expense get(Long id,Long user){return owned(id,user);}
 @Transactional public void save(Long id,Long userId,Long categoryId,BigDecimal amount,LocalDate date,String note,String paymentMethod){
  if(amount.signum()<=0)throw new IllegalArgumentException("Amount must be greater than zero.");
  if(note!=null&&note.length()>240)throw new IllegalArgumentException("Keep the note under 240 characters.");
  if(!List.of("UPI","Card","Cash","Bank transfer","Other").contains(paymentMethod))throw new IllegalArgumentException("Choose a valid payment method.");
  ExpenseUser user=users.get(userId); Category category=categories.findById(categoryId).orElseThrow(()->new IllegalArgumentException("Choose a valid category."));
  String clean=note==null?"":note.trim(); if(id==null)expenses.save(new Expense(user,category,amount,date,clean,paymentMethod));else owned(id,userId).update(category,amount,date,clean,paymentMethod);
 }
 @Transactional public void delete(Long id,Long user){expenses.delete(owned(id,user));}
 private Expense owned(Long id,Long user){return expenses.findByIdAndUser_Id(id,user).orElseThrow(()->new IllegalArgumentException("Expense not found in this profile."));}
}
