package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.CartItemRepository;
import com.example.ecommerce.Repo.OrderItemRepository;
import com.example.ecommerce.Repo.OrderRepository;
import com.example.ecommerce.Repo.ProductRepository;
import com.example.ecommerce.dto.*;
import com.example.ecommerce.model.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Pageable;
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
    @Caching(evict = {
            @CacheEvict(value = "user_orders", key = "#user.id"),
            @CacheEvict(value = "user_cart", key = "#user.id"),
            @CacheEvict(value = "orders_by_status", allEntries = true),
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "product", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true),
            @CacheEvict(value = "account_dashboard", allEntries = true)
    })
    public Order createOrder(User user, OrderRequestDTO orderRequest) {
        ShippingAddressDTO shipping = orderRequest.getShippingAddressDTO();
        List<ProductDTO> items = orderRequest.getProductDTO();

        List<Long> productIds = items.stream().map(ProductDTO::getId).toList();
        List<Product> products = productRepository.findAllById(productIds);

        if (products.size() != items.size()) {
            throw new RuntimeException("One or more products were not found!");
        }

        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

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
        order.setStatus("PROCESSING");

        List<OrderItem> orderItems = new ArrayList<>();

        for (ProductDTO item : items) {
            Product product = productMap.get(item.getId());

            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            product.setStock(product.getStock() - item.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPriceAtPurchase(item.getPrice());
            orderItems.add(orderItem);
        }

        order.setOrderItems(orderItems);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setTransactionID("TXN-" + UUID.randomUUID().toString().substring(0, 15).toUpperCase());
        payment.setPaymentMethod(shipping.getPaymentMethod());
        System.out.println("COD".equalsIgnoreCase(shipping.getPaymentMethod()) ? "PENDING" : "PAID");
        payment.setPaymentStatus("COD".equalsIgnoreCase(shipping.getPaymentMethod()) ? "PENDING" : "PAID");
        payment.setAmount(order.getAmount());
        payment.setOrder(order);

        order.setPayment(payment);

        List<Long> cartItemIds = items.stream()
                .map(ProductDTO::getCartItem) // Assuming getCartItem() returns the CartItem ID (Long)
                .filter(Objects::nonNull)      // Safety check to ignore null values
                .toList();

        if (!cartItemIds.isEmpty()) {
            cartItemRepository.deleteAllByIdInBatch(cartItemIds);
        }


        return orderRepository.save(order);

    }

    @Transactional
    @Cacheable(
            value = "user_orders",
            key = "#user.id"
    )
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
                                        .size(orderItem.getProduct().getSize())
                                        .category(orderItem.getProduct().getCategory().getName())
                                        .price(orderItem.getPriceAtPurchase())
                                        .brand(orderItem.getProduct().getBrand())
                                        .quantity(orderItem.getQuantity())
                                        .build())
                                .toList())
                        .build())
                .toList();
    }

    @Cacheable(
            value = "orders_by_status",
            key = "{#status, #pageable.pageNumber, #pageable.pageSize, #pageable.sort.toString()}"
    )
    @Transactional
    public List<Order> getOrderByStatus(String status , Pageable pageable) {
        List<Order> orders = orderRepository.findByStatus(status, pageable);
        return orders;
    }


    @Transactional
    public List<OrderResponeDTO> prepareOrderWithMaskforPACKAGEWORKERS(List<Order> orders) {
        return orders.stream()
                .map(order -> OrderResponeDTO.builder()
                        .Id(order.getId())
                        .name(maskName(order.getName()))
                        .phone("xxxxx"+order.getPhone().substring(5))
                        .city(order.getCity())
                        .state(order.getState())
                        .paymentStatus(order.getPayment().getPaymentStatus())
                        .amount(order.getAmount())
                        .status(order.getStatus())
                        .dateTime(order.getDate())
                        .items(order.getOrderItems().stream()
                                .map(orderItem -> OrderItemforProductDTO.builder()
                                        .id(orderItem.getProduct().getId())
                                        .name(orderItem.getProduct().getName())
                                        .size(orderItem.getProduct().getSize())
                                        .category(orderItem.getProduct().getCategory().getName())
                                        .price(orderItem.getPriceAtPurchase())
                                        .brand(orderItem.getProduct().getBrand())
                                        .quantity(orderItem.getQuantity())
                                        .build())
                                .toList())
                        .build())
                .toList();
    }

    public String maskName(String name){
        Integer l = name.length();
        String str = "";
        for(Integer i=0 ; i<=l/2 ; i++){
            str += "*";
        }
        return name.substring(0, l/2)+str;
    }


    @Transactional
    @Caching(
            put = {
                    @CachePut(value = "orders", key = "#id", unless = "#result == null")
            },
            evict = {
                    @CacheEvict(value = "orders_by_status", allEntries = true),
                    @CacheEvict(value = "user_orders", key = "#result.user.id", condition = "#result != null"),
                    @CacheEvict(value = "dashboard", allEntries = true),
                    @CacheEvict(value = "account_dashboard", allEntries = true)
            }
    )
    public Order updateStatus(Long id, String status) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("order is not Found!"));

        if("DELIVERED".equals(status) && !order.getPayment().getPaymentStatus().equals("PAID"))
        {
            order.getPayment().setPaymentStatus("PAID");
        }
        order.setStatus(status);

        return orderRepository.save(order);
    }

    @Transactional
    public List<Object[]> getOrderStatusCount() {
        List<Object[]> results = orderRepository.countOrdersByAllStatuses();
        for (Object[] row : results) {
            String status = (String) row[0];
            Long count = (Long) row[1];

            System.out.println("Status: " + status + ", Count: " + count);
        }
        return results;
    }

    @Transactional
    @Cacheable(
            value = "orders",
            key = "#orderId",
            unless = "#result == null"
    )
    public Order findOrder(Long orderId) {
        return orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not Found!"));
    }

    @Transactional
    public OrderDeliveryResponeDto prepareOrderforDelivery(Order order){
        return OrderDeliveryResponeDto.builder()
                .id(order.getId())
                .name(order.getName())
                .phone(order.getPhone())
                .address(order.getAddress() +  ", " + order.getCity() + ", " + order.getState())
                .amount(order.getAmount())
                .paymentStatus(order.getPayment().getPaymentStatus())
                .paymentMethod(order.getPayment().getPaymentMethod())
                .orderStatus(order.getStatus())
                .build();
    }
}
