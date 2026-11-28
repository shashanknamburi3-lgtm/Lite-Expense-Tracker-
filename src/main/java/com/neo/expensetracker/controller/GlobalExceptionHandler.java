package com.neo.expensetracker.controller;
import org.slf4j.*;import org.springframework.dao.DataAccessException;import org.springframework.ui.Model;import org.springframework.web.bind.annotation.*;
@ControllerAdvice public class GlobalExceptionHandler {
 private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class);
 @ExceptionHandler(DataAccessException.class) public String database(DataAccessException e,Model m){log.error("Database operation failed",e);m.addAttribute("errorTitle","We couldn't reach your data");m.addAttribute("errorMessage","Check that the database is running and the app connection settings are correct.");return "error";}
 @ExceptionHandler(Exception.class) public String other(Exception e,Model m){log.error("Request failed",e);m.addAttribute("errorTitle","Something went wrong");m.addAttribute("errorMessage","Return to your expense list and try again.");return "error";}
}
