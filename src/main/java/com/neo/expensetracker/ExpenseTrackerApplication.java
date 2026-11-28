package com.neo.expensetracker;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
@SpringBootApplication
public class ExpenseTrackerApplication extends SpringBootServletInitializer {
 public static void main(String[] args) { SpringApplication.run(ExpenseTrackerApplication.class,args); }
 @Override protected SpringApplicationBuilder configure(SpringApplicationBuilder app) { return app.sources(ExpenseTrackerApplication.class); }
}
