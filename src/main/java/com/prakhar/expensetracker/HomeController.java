package com.prakhar.expensetracker;

import com.prakhar.expensetracker.entity.Transaction;
import com.prakhar.expensetracker.service.TransactionService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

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

        List<Transaction> transactions =
                transactionService.getAllTransactions();

         BigDecimal highestExpense = transactions.stream()
        .filter(t -> "EXPENSE".equals(t.getType()))
        .map(Transaction::getAmount)
        .filter(amount -> amount != null)
        .max(BigDecimal::compareTo)
        .orElse(BigDecimal.ZERO);

        BigDecimal lowestExpense = transactions.stream()
        .filter(t -> "EXPENSE".equals(t.getType()))
        .map(Transaction::getAmount)
        .filter(amount -> amount != null)
        .min(BigDecimal::compareTo)
        .orElse(BigDecimal.ZERO);

model.addAttribute("lowestExpense", lowestExpense);

model.addAttribute("highestExpense", highestExpense);

        long expenseCount = transactions.stream()
        .filter(t -> "EXPENSE".equals(t.getType()))
        .count();

BigDecimal averageExpense = expenseCount > 0
        ? transactions.stream()
            .filter(t -> "EXPENSE".equals(t.getType()))
            .map(Transaction::getAmount)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(expenseCount), 2,
                    java.math.RoundingMode.HALF_UP)
        : BigDecimal.ZERO;

model.addAttribute("averageExpense", averageExpense);

        // Current Month Summary
        LocalDate today = LocalDate.now();

        BigDecimal monthlyIncome = BigDecimal.ZERO;
        BigDecimal monthlyExpenses = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            if (transaction.getDate() != null
                    && transaction.getDate().getMonth() == today.getMonth()
                    && transaction.getDate().getYear() == today.getYear()) {

                if ("INCOME".equals(transaction.getType())) {
                    monthlyIncome =
                            monthlyIncome.add(transaction.getAmount());
                }

                else if ("EXPENSE".equals(transaction.getType())) {
                    monthlyExpenses =
                            monthlyExpenses.add(transaction.getAmount());
                }
            }
        }

        model.addAttribute("transactions", transactions);
        model.addAttribute("totalTransactions", transactions.size());

        model.addAttribute("totalIncome", income);
        model.addAttribute("totalExpenses", expenses);
        model.addAttribute("totalBalance", income.subtract(expenses));

        model.addAttribute("monthlyIncome", monthlyIncome);
        model.addAttribute("monthlyExpenses", monthlyExpenses);
        model.addAttribute("monthlyBalance",
                monthlyIncome.subtract(monthlyExpenses));

        return "index";
    }
}
