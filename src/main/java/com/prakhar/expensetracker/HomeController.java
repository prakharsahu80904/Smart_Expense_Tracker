package com.prakhar.expensetracker;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

@GetMapping("/transactions/add")
public String showTransactionForm() {
    return "transaction-form";
}

}
