package com.prakhar.expensetracker;

import com.prakhar.expensetracker.entity.Transaction;
import com.prakhar.expensetracker.service.TransactionService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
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

        // Highest Expense
        BigDecimal highestExpense = transactions.stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .map(Transaction::getAmount)
                .filter(amount -> amount != null)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        // Lowest Expense
        BigDecimal lowestExpense = transactions.stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .map(Transaction::getAmount)
                .filter(amount -> amount != null)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        // Average Expense
        List<BigDecimal> expenseAmounts = transactions.stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .map(Transaction::getAmount)
                .filter(amount -> amount != null)
                .toList();

        BigDecimal averageExpense = expenseAmounts.isEmpty()
                ? BigDecimal.ZERO
                : expenseAmounts.stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(
                        BigDecimal.valueOf(expenseAmounts.size()),
                        2,
                        java.math.RoundingMode.HALF_UP
                    );

        // Current Month Summary
        LocalDate today = LocalDate.now();

        BigDecimal monthlyIncome = BigDecimal.ZERO;
        BigDecimal monthlyExpenses = BigDecimal.ZERO;
        BigDecimal monthlyHighestExpense = BigDecimal.ZERO;

        long monthlyTransactionCount = 0;

        // Today's Expenses
        BigDecimal todayExpenses = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            if (transaction.getDate() == null) {
                continue;
            }

            // Current Month Transactions
            if (transaction.getDate().getMonth() == today.getMonth()
                    && transaction.getDate().getYear() == today.getYear()) {

                monthlyTransactionCount++;

                if ("INCOME".equals(transaction.getType())
                        && transaction.getAmount() != null) {

                    monthlyIncome =
                            monthlyIncome.add(transaction.getAmount());
                }

                else if ("EXPENSE".equals(transaction.getType())
                        && transaction.getAmount() != null) {

                    monthlyExpenses =
                            monthlyExpenses.add(transaction.getAmount());

                    if (transaction.getAmount()
                            .compareTo(monthlyHighestExpense) > 0) {

                        monthlyHighestExpense =
                                transaction.getAmount();
                    }
                }
            }

            // Today's Expenses
            if (transaction.getDate().equals(today)
                    && "EXPENSE".equals(transaction.getType())
                    && transaction.getAmount() != null) {

                todayExpenses =
                        todayExpenses.add(transaction.getAmount());
            }
        }

        // Weekly Expenses (Monday to Sunday)
        LocalDate startOfWeek = today.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
        );

        LocalDate endOfWeek = startOfWeek.plusDays(6);

        BigDecimal weeklyExpenses = transactions.stream()
                .filter(t -> t.getDate() != null)
                .filter(t -> !t.getDate().isBefore(startOfWeek))
                .filter(t -> !t.getDate().isAfter(endOfWeek))
                .filter(t -> "EXPENSE".equals(t.getType()))
                .map(Transaction::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Dashboard Attributes
        model.addAttribute("transactions", transactions);
        model.addAttribute("totalTransactions", transactions.size());

        model.addAttribute("totalIncome", income);
        model.addAttribute("totalExpenses", expenses);
        model.addAttribute("totalBalance", income.subtract(expenses));

        model.addAttribute("highestExpense", highestExpense);
        model.addAttribute("lowestExpense", lowestExpense);
        model.addAttribute("averageExpense", averageExpense);

        model.addAttribute("monthlyIncome", monthlyIncome);
        model.addAttribute("monthlyExpenses", monthlyExpenses);
        model.addAttribute("monthlyBalance",
                monthlyIncome.subtract(monthlyExpenses));

        model.addAttribute("monthlyHighestExpense",
                monthlyHighestExpense);

        model.addAttribute("monthlyTransactionCount",
                monthlyTransactionCount);

        model.addAttribute("todayExpenses", todayExpenses);

        model.addAttribute("weeklyExpenses", weeklyExpenses);

        return "index";
    }
}
