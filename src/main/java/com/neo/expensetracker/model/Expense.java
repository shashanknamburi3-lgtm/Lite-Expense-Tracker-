package com.neo.expensetracker.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="expenses",indexes=@Index(name="idx_expenses_user_date",columnList="user_id, expense_date"))
public class Expense {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private ExpenseUser user;
 @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="category_id",nullable=false) private Category category;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
 @Column(name="expense_date",nullable=false) private LocalDate expenseDate;
 @Column(length=240) private String note;
 @Column(name="payment_method",nullable=false,length=20) private String paymentMethod;
 protected Expense() {}
 public Expense(ExpenseUser user,Category category,BigDecimal amount,LocalDate date,String note,String paymentMethod){this.user=user;this.category=category;this.amount=amount;this.expenseDate=date;this.note=note;this.paymentMethod=paymentMethod;}
 public void update(Category category,BigDecimal amount,LocalDate date,String note,String paymentMethod){this.category=category;this.amount=amount;this.expenseDate=date;this.note=note;this.paymentMethod=paymentMethod;}
 public Long getId(){return id;} public Category getCategory(){return category;} public BigDecimal getAmount(){return amount;} public LocalDate getExpenseDate(){return expenseDate;} public String getNote(){return note;} public String getPaymentMethod(){return paymentMethod;}
}
