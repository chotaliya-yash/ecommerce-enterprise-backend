package com.example.ecommerce.Repo;

import com.example.ecommerce.model.ExpenseRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRecordRepository extends JpaRepository<ExpenseRecord, Long> {
}