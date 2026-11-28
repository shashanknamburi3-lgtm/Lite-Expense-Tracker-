package com.neo.expensetracker.model;
import jakarta.persistence.*;
@Entity @Table(name="users")
public class ExpenseUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="full_name",nullable=false,length=100) private String fullName;
 @Column(nullable=false,unique=true,length=160) private String email;
 @Column(name="password_hash",length=100) private String passwordHash;
 protected ExpenseUser() {}
 public ExpenseUser(String fullName,String email,String passwordHash){this.fullName=fullName;this.email=email;this.passwordHash=passwordHash;}
 public Long getId(){return id;} public String getFullName(){return fullName;} public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;}
 public void changePassword(String passwordHash){this.passwordHash=passwordHash;}
}
