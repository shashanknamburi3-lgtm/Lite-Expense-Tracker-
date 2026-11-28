package com.neo.expensetracker.service;
import com.neo.expensetracker.model.Category;
import com.neo.expensetracker.repository.CategoryRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration public class CategoryInitializer {
 @Bean ApplicationRunner seedCategories(CategoryRepository repository){return args->{if(repository.count()==0)for(String n:new String[]{"Food","Travel","Study","Bills","Shopping","Health","Other"})repository.save(new Category(n));};}
}
