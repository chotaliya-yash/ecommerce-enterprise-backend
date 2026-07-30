package com.example.ecommerce.Controller;

import com.example.ecommerce.Repo.OrderRepository;
import com.example.ecommerce.Service.OrderService;
import com.example.ecommerce.dto.OrderResponeDTO;
import com.example.ecommerce.dto.OrderStatus;
import com.example.ecommerce.model.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/delivery")
public class DeliveryController {

    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderRepository orderRepository;

    @GetMapping("/processing")
    @PreAuthorize("hasRole('PACKAGEWORKERS')")
    public ResponseEntity<?> getorder(
            @PageableDefault(size = 2, sort = "id") Pageable pageable){
        List<Order> orders = orderService.getOrderByStatus("PROCESSING" , pageable);

        if(orders != null) {
            List<OrderResponeDTO> orderResponeDTOS = orderService.prepareOrderWithMaskforPACKAGEWORKERS(orders);
            return ResponseEntity.ok(orderResponeDTOS);
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/status/{id}")
    @PreAuthorize("hasAnyRole('PACKAGEWORKERS' , 'DELIVERYWORKERS')")
    public ResponseEntity<?> changeStatus(@PathVariable Long id,
                                          @RequestBody OrderStatus orderStatus){
        if (orderStatus.getStatus() == null || orderStatus.getStatus().trim().isEmpty()) {
            throw new RuntimeException("Order status is empty!");
        }

        Order updatedOrder = orderService.updateStatus(id, orderStatus.getStatus());

        return ResponseEntity.ok(Map.of(
                "message", "Order status updated successfully",
                "orderId", updatedOrder.getId(),
                "status", updatedOrder.getStatus()
        ));
    }
    @GetMapping("/order/{Order_id}")
    @PreAuthorize("hasAnyRole('DELIVERYWORKERS')")
    public ResponseEntity<?> getOrderById(@PathVariable Long Order_id){
        if(Order_id == null) {
            return ResponseEntity.badRequest().body("order id is empty!");
        }

        Order fetchOrder = orderService.findOrder(Order_id);

        if (fetchOrder == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Order not found.");
        }

        if(fetchOrder.getStatus().equals("PROCESSING")){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("this Order is not ready for delivery");
        }

        return ResponseEntity.ok(orderService.prepareOrderforDelivery(fetchOrder));
    }
}
