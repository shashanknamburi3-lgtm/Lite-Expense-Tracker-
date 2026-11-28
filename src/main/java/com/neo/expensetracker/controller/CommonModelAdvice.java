package com.neo.expensetracker.controller;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
@ControllerAdvice public class CommonModelAdvice {@ModelAttribute("userName") public Object userName(HttpSession session){return session.getAttribute("userName");}}
