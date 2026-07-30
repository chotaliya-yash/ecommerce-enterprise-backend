package com.example.ecommerce.Repo;

import com.example.ecommerce.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.paymentStatus = :status")
    Long findByAmountCount(@Param("status") String status);

    @Query("SELECT COALESCE(SUM(p.amount), 0.0) FROM Payment p WHERE p.paymentStatus = 'PAID' AND p.date BETWEEN :F AND :T")
    Double findPaymentTotalbyDate(@Param("F") LocalDateTime F, @Param("T") LocalDateTime T);
}