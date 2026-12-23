package com.prakhar.expensetracker.controller;

import com.prakhar.expensetracker.entity.Transaction;
import com.prakhar.expensetracker.service.TransactionService;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/transactions/add")
    public String showTransactionForm(Model model) {
        model.addAttribute("transaction", new Transaction());
        return "transaction-form";
    }

    @PostMapping("/transactions/save")
    public String saveTransaction(
            @Valid @ModelAttribute("transaction") Transaction transaction,
            BindingResult result) {

        if (result.hasErrors()) {
            return "transaction-form";
        }

        transactionService.saveTransaction(transaction);

        return "redirect:/";
    }
    @PostMapping("/transactions/delete/{id}")
public String deleteTransaction(@PathVariable Long id) {

    transactionService.deleteTransaction(id);

    return "redirect:/";
}
@GetMapping("/transactions/edit/{id}")
public String editTransaction(@PathVariable Long id, Model model) {

    Transaction transaction = transactionService.getTransactionById(id);

    model.addAttribute("transaction", transaction);

    return "transaction-form";
}

@PostMapping("/transactions/update/{id}")
public String updateTransaction(
        @PathVariable Long id,
        @Valid @ModelAttribute("transaction") Transaction transaction,
        BindingResult result) {

    if (result.hasErrors()) {
        return "transaction-form";
    }

    transaction.setId(id);
    transactionService.saveTransaction(transaction);

    return "redirect:/";
}
}
