package com.example.ecommerce.Controller;

import com.example.ecommerce.Service.PaymentService;
import com.example.ecommerce.dto.MonthAndAmount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/account")
public class AccountantController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getAccountDetails(){

        List<MonthAndAmount> monthArray = paymentService.getFromTODateOrder(paymentService.getLastMonthDate(2));

        return ResponseEntity.ok(monthArray);
    }
}
