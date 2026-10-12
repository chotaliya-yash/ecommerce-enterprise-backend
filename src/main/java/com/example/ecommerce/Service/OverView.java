package com.example.ecommerce.Service;

import com.example.ecommerce.dto.DashBoardDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OverView {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private UserService userService;

    @PreAuthorize("hasRole('SUPERVISOR')")
    @Transactional
    @Cacheable(value = "dashboard")
    public DashBoardDTO dashBoard() {

        List<Object[]> Result = orderService.getOrderStatusCount();
        Long shippingCount = Result.stream()
                .filter(row -> "SHIPPING".equals(row[0]))
                .map(row -> (Long) row[1])
                .findFirst()
                .orElse(0L);

        Long OrderCount = 0L;
        for (Object[] row : Result) {
            OrderCount += (Long) row[1];
        }

        return DashBoardDTO.builder()
                .TotalUser(userService.getTotalCountByRole(new ArrayList<>(List.of("SUPERVISOR", "MANAGER", "PACKAGEWORKERS","DELIVERYWORKERS", "ACCOUNTANT"))))
                .TotalEmployee(userService.getTotalCountByRole(new ArrayList<>(List.of("CUSTOMERS"))))
                .TotalProduct(productService.getTotalProductCount())
                .TotalIncome(paymentService.getTotalIncome())
                .TotalShipping(shippingCount)
                .TotalOrder(OrderCount)
                .build();
    }
}
