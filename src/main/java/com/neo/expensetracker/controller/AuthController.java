package com.neo.expensetracker.controller;
import com.neo.expensetracker.model.ExpenseUser;
import com.neo.expensetracker.service.ExpenseUserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller public class AuthController {
 private final ExpenseUserService users; public AuthController(ExpenseUserService users){this.users=users;}
 @GetMapping("/") public String home(HttpSession s){return s.getAttribute("userId")==null?"redirect:/login":"redirect:/expenses";}
 @GetMapping("/login") public String login(HttpSession s){return s.getAttribute("userId")==null?"login":"redirect:/expenses";}
 @PostMapping("/login") public String start(@RequestParam String fullName,@RequestParam String email,HttpSession s,Model m){
  String n=fullName.trim(),e=email.trim(); if(n.isBlank()||n.length()>100||!e.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")){m.addAttribute("error","Enter your name and a valid email address.");m.addAttribute("fullName",n);m.addAttribute("email",e);return "login";}
  ExpenseUser user=users.findOrCreate(n,e);s.setAttribute("userId",user.getId());s.setAttribute("userName",user.getFullName());s.setMaxInactiveInterval(1800);return "redirect:/expenses";
 }
 @PostMapping("/logout") public String logout(HttpSession s){s.invalidate();return "redirect:/login?loggedOut";}
}
