package com.neo.expensetracker.controller;
import com.neo.expensetracker.model.Expense;
import com.neo.expensetracker.service.ExpenseService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
@Controller @RequestMapping("/expenses") public class ExpenseController {
 private final ExpenseService service; public ExpenseController(ExpenseService service){this.service=service;}
 @GetMapping public String list(@RequestParam(defaultValue="") String month,HttpSession s,Model m){Long uid=userId(s);if(uid==null)return "redirect:/login";LocalDate a=null,b=null;if(!month.isBlank())try{YearMonth ym=YearMonth.parse(month);a=ym.atDay(1);b=ym.atEndOfMonth();}catch(Exception e){m.addAttribute("error","Use month format YYYY-MM.");month="";}List<Expense> rows=service.list(uid,a,b);m.addAttribute("expenses",rows);m.addAttribute("total",service.total(rows));m.addAttribute("month",month);return "expenses";}
 @GetMapping("/new") public String create(HttpSession s,Model m){if(userId(s)==null)return "redirect:/login";m.addAttribute("form",form(null));m.addAttribute("categories",service.categories());m.addAttribute("pageTitle","Add an expense");return "expense-form";}
 @GetMapping("/{id}/edit") public String edit(@PathVariable Long id,HttpSession s,Model m,RedirectAttributes r){Long uid=userId(s);if(uid==null)return "redirect:/login";try{Expense e=service.get(id,uid);m.addAttribute("form",form(e));m.addAttribute("categories",service.categories());m.addAttribute("pageTitle","Edit expense");return "expense-form";}catch(IllegalArgumentException ex){r.addFlashAttribute("error",ex.getMessage());return "redirect:/expenses";}}
 @PostMapping("/save") public String save(@RequestParam(required=false)String id,@RequestParam String amount,@RequestParam String expenseDate,@RequestParam String categoryId,@RequestParam(defaultValue="")String note,HttpSession s,Model m,RedirectAttributes r){Long uid=userId(s);if(uid==null)return "redirect:/login";Map<String,String> f=new LinkedHashMap<>();f.put("id",id==null?"":id);f.put("amount",amount);f.put("expenseDate",expenseDate);f.put("categoryId",categoryId);f.put("note",note);try{BigDecimal value=new BigDecimal(amount.trim()).setScale(2,RoundingMode.HALF_UP);LocalDate date=LocalDate.parse(expenseDate);Long cat=Long.valueOf(categoryId),key=id==null||id.isBlank()?null:Long.valueOf(id);service.save(key,uid,cat,value,date,note);r.addFlashAttribute("success",key==null?"Expense added.":"Expense updated.");return "redirect:/expenses";}catch(NumberFormatException|DateTimeParseException ex){m.addAttribute("error","Enter a valid amount, date, and category.");}catch(IllegalArgumentException ex){m.addAttribute("error",ex.getMessage());}m.addAttribute("form",f);m.addAttribute("categories",service.categories());m.addAttribute("pageTitle",id==null||id.isBlank()?"Add an expense":"Edit expense");return "expense-form";}
 @PostMapping("/{id}/delete") public String delete(@PathVariable Long id,HttpSession s,RedirectAttributes r){Long uid=userId(s);if(uid==null)return "redirect:/login";try{service.delete(id,uid);r.addFlashAttribute("success","Expense deleted.");}catch(IllegalArgumentException ex){r.addFlashAttribute("error",ex.getMessage());}return "redirect:/expenses";}
 private static Long userId(HttpSession s){Object v=s.getAttribute("userId");return v instanceof Long l?l:null;}
 private static Map<String,String> form(Expense e){Map<String,String> f=new LinkedHashMap<>();f.put("id",e==null?"":e.getId().toString());f.put("amount",e==null?"":e.getAmount().toPlainString());f.put("expenseDate",e==null?LocalDate.now().toString():e.getExpenseDate().toString());f.put("categoryId",e==null?"":e.getCategory().getId().toString());f.put("note",e==null?"":Objects.toString(e.getNote(),""));return f;}
}
