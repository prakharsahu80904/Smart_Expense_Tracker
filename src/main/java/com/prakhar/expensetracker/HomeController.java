package com.prakhar.expensetracker;

import com.prakhar.expensetracker.service.TransactionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;

@Controller
public class HomeController {

    private final TransactionService transactionService;

    public HomeController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/")
    public String home(Model model) {

        BigDecimal income = transactionService.getTotalIncome();
        BigDecimal expenses = transactionService.getTotalExpenses();

        model.addAttribute("transactions",
                transactionService.getAllTransactions());

        model.addAttribute("totalIncome", income);
        model.addAttribute("totalExpenses", expenses);
        model.addAttribute("totalBalance", income.subtract(expenses));

        return "index";
    }
}