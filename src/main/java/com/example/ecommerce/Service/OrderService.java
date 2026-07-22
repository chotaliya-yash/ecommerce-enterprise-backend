package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.CartItemRepository;
import com.example.ecommerce.Repo.OrderItemRepository;
import com.example.ecommerce.Repo.OrderRepository;
import com.example.ecommerce.Repo.ProductRepository;
import com.example.ecommerce.dto.*;
import com.example.ecommerce.model.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CartItemRepository cartItemRepository;

    @Transactional
    public Order createOrder(User user, OrderRequestDTO orderRequest) {
        // 1. Extract shipping & item data
        ShippingAddressDTO shipping = orderRequest.getShippingAddressDTO();
        List<ProductDTO> items = orderRequest.getProductDTO();

        // 2. Batch fetch products (Step 2 & 3 from previous answer)
        List<Long> productIds = items.stream().map(ProductDTO::getId).toList();
        List<Product> products = productRepository.findAllById(productIds);

        if (products.size() != items.size()) {
            throw new RuntimeException("One or more products were not found!");
        }

        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        // -------------------------------------------------------------
        // STEP 4: Process items, deduct stock, & create OrderItem records
        // -------------------------------------------------------------

        // Create parent Order
        Order order = new Order();
        order.setUser(user);
        order.setName(shipping.getName());
        order.setEmail(shipping.getEmail());
        order.setPhone(shipping.getPhone());
        order.setAddress(shipping.getAddress());
        order.setCity(shipping.getCity());
        order.setState(shipping.getState());
        order.setAmount(shipping.getAmount());
        order.setShippingCost(shipping.getShippingCost());
        order.setStatus("Processing");

        List<OrderItem> orderItems = new ArrayList<>();

        for (ProductDTO item : items) {
            Product product = productMap.get(item.getId());

            // Check stock availability
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            // Deduct inventory stock
            product.setStock(product.getStock() - item.getQuantity());

            // Create child OrderItem entity
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPriceAtPurchase(item.getPrice());
            orderItems.add(orderItem);
        }

        order.setOrderItems(orderItems);

        // Create Payment Record
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setTransactionID("TXN-" + UUID.randomUUID().toString().substring(0, 15).toUpperCase());
        payment.setPaymentMethod(shipping.getPaymentMethod());
        System.out.println("COD".equalsIgnoreCase(shipping.getPaymentMethod()) ? "PENDING" : "PAID");
        payment.setPaymentStatus("COD".equalsIgnoreCase(shipping.getPaymentMethod()) ? "PENDING" : "PAID");
        payment.setAmount(order.getAmount());
        payment.setOrder(order);

        order.setPayment(payment);

        // remove from cart
        List<Long> cartItemIds = items.stream()
                .map(ProductDTO::getCartItem) // Assuming getCartItem() returns the CartItem ID (Long)
                .filter(Objects::nonNull)      // Safety check to ignore null values
                .toList();

        if (!cartItemIds.isEmpty()) {
            // Option A: Direct database bulk deletion by ID (Recommended)
            cartItemRepository.deleteAllByIdInBatch(cartItemIds);
        }


        // Save Order (CascadeType.ALL will save OrderItems and Payment automatically)
        return orderRepository.save(order);

    }

    @Transactional
    public List<Order> getOrdersForUser(User user) {
        List<Order> userOrders = orderRepository.findByUserWithDetails(user);
        return userOrders;
    }

    public List<OrderResponeDTO> prepareOrder(List<Order> orders) {
        return orders.stream()
                .map(order -> OrderResponeDTO.builder()
                        .Id(order.getId())
                        .phone(order.getPhone())
                        .address(order.getAddress())
                        .email(order.getEmail())
                        .city(order.getCity())
                        .state(order.getState())
                        .paymentMethod(order.getPayment().getTransactionID())
                        .paymentStatus(order.getPayment().getPaymentStatus())
                        .amount(order.getAmount())
                        .status(order.getStatus())
                        .dateTime(order.getDate())
                        .shippingCost(order.getShippingCost())
                        .items(order.getOrderItems().stream()
                                .map(orderItem -> OrderItemforProductDTO.builder()
                                        .id(orderItem.getProduct().getId())
                                        .name(orderItem.getProduct().getName())
                                        .category(orderItem.getProduct().getCategory().getName())
                                        .price(orderItem.getPriceAtPurchase())
                                        .brand(orderItem.getProduct().getBrand())
                                        .quantity(orderItem.getQuantity())
                                        .build())
                                .toList())
                        .build())
                .toList();
    }
}
