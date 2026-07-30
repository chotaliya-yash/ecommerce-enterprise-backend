package com.example.ecommerce.Controller;

import com.example.ecommerce.Service.ExpenseRecordService;
import com.example.ecommerce.dto.RequestExpenseDTO;
import com.example.ecommerce.model.ExpenseRecord;
import com.example.ecommerce.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseRecordService expenseRecordService;

    @PostMapping("/")
    public ResponseEntity<?> createExpense(
            @AuthenticationPrincipal User user,
            @RequestBody RequestExpenseDTO requestExpenseDTO) {
        ExpenseRecord expenseRecord = expenseRecordService.createExpense(user , requestExpenseDTO);
        return ResponseEntity.ok(expenseRecord);
    }

    @GetMapping("/")
    public ResponseEntity<?> getExpense(){
        List<ExpenseRecord> expenseRecordList = expenseRecordService.getAllExpense();
        if(expenseRecordList != null){
            return ResponseEntity.ok(expenseRecordList);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> createExpense(
            @PathVariable Long id,
            @AuthenticationPrincipal User user,
            @RequestBody RequestExpenseDTO requestExpenseDTO) throws AccessDeniedException {
        ExpenseRecord expenseRecord = expenseRecordService.updateExpense(id ,  user , requestExpenseDTO);
        return ResponseEntity.ok(expenseRecord);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> removeExpense(@PathVariable Long id){
        boolean expense = expenseRecordService.removeExpense(id);
        if(expense){
            return ResponseEntity.ok("Expense deleted.");
        }
        else {
            return ResponseEntity.ok("Expense not deleted.");
        }
    }
}