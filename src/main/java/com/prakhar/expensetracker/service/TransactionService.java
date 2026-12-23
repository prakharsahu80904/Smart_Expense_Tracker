package com.prakhar.expensetracker.service;

import com.prakhar.expensetracker.entity.Transaction;
import com.prakhar.expensetracker.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import java.util.List;
import java.math.BigDecimal;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction saveTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }

    public BigDecimal getTotalIncome() {
        return transactionRepository.findAll()
                .stream()
                .filter(t -> "INCOME".equals(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalExpenses() {
        return transactionRepository.findAll()
                .stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public Transaction getTransactionById(Long id) {
    return transactionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Transaction not found"));
}
}