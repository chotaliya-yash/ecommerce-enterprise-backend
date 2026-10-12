package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.ExpenseRecordRepository;
import com.example.ecommerce.dto.RequestExpenseDTO;
import com.example.ecommerce.model.ExpenseRecord;
import com.example.ecommerce.model.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.List;

@Service
public class ExpenseRecordService {

    @Autowired
    private ExpenseRecordRepository expenseRecordRepository;

    @Transactional
    @CacheEvict(value = "expenses", allEntries = true)
    public ExpenseRecord createExpense(User user, RequestExpenseDTO requestExpenseDTO) {
        ExpenseRecord expenseRecord = ExpenseRecord.builder()
                .title(requestExpenseDTO.getTitle())
                .description(requestExpenseDTO.getDescription())
                .amount(requestExpenseDTO.getAmount())
                .category(requestExpenseDTO.getCategory())
                .paymentMethod(requestExpenseDTO.getPaymentMethod())
                .expenseDate(requestExpenseDTO.getExpenseDate())
                .recordedBy(user.getPosition())
                .build();
        return expenseRecordRepository.save(expenseRecord);
    }

    @Transactional
    @Cacheable(value = "expenses")
    public List<ExpenseRecord> getAllExpense() {
        return expenseRecordRepository.findAll();
    }

    @Transactional
    @CacheEvict(value = "expenses", allEntries = true)
    public Boolean removeExpense(Long id) {
        if (id == null) {
            throw new RuntimeException("id is missing!");
        }

        return expenseRecordRepository.findById(id)
                .map(expense -> {
                    expenseRecordRepository.delete(expense);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    @CacheEvict(value = "expenses", allEntries = true)
    public ExpenseRecord updateExpense(Long id, User user, RequestExpenseDTO requestExpenseDTO) throws AccessDeniedException {
        if (id == null) {
            throw new IllegalArgumentException("Expense ID is required");
        }

        ExpenseRecord expenseRecord = expenseRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense record not found with ID: " + id));

        if (!expenseRecord.getRecordedBy().equals(expenseRecord.getRecordedBy())) {
            throw new AccessDeniedException("You do not have permission to update this expense");
        }

        expenseRecord.setTitle(requestExpenseDTO.getTitle());
        expenseRecord.setAmount(requestExpenseDTO.getAmount());
        expenseRecord.setDescription(requestExpenseDTO.getDescription());
        expenseRecord.setPaymentMethod(requestExpenseDTO.getPaymentMethod());
        expenseRecord.setCategory(requestExpenseDTO.getCategory());

        if (requestExpenseDTO.getExpenseDate() != null) {
            expenseRecord.setExpenseDate(requestExpenseDTO.getExpenseDate());
        }

        return expenseRecordRepository.save(expenseRecord);
    }
}
