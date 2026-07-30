package com.example.ecommerce.Controller;

import com.example.ecommerce.Security.AuthService;
import com.example.ecommerce.Service.CartService;
import com.example.ecommerce.Service.OrderService;
import com.example.ecommerce.Service.ProductService;
import com.example.ecommerce.Service.UserService;
import com.example.ecommerce.dto.*;
import com.example.ecommerce.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

//    @GetMapping("/profile")
//    @PreAuthorize("Role('CUSTOMERS')")
//    public ResponseEntity<UserDTO> Profile(@AuthenticationPrincipal User loggedInUser) {
//        if (loggedInUser == null) {
//            return ResponseEntity.status(401).build(); // Unauthorized
//        }
//        Cart cart = cartService.getCart(loggedInUser.getId());
//
//        List<CartItemResponse> response = cart.getCartItems().stream()
//                .map(item -> new CartItemResponse(item.getId(), item.getQuantity(), new ProductDTO(item.getProduct())))
//                .collect(Collectors.toList());
//
//       UserDTO userDTO = userService.getProfile(loggedInUser);
//        return ResponseEntity.ok(userDTO);
//    }

    @GetMapping("/orderuserdetails")
    @PreAuthorize("hasRole('CUSTOMERS')")
    public ResponseEntity<UserDetailsForOrderDTO> getDetailforOrder(@AuthenticationPrincipal User user){
        UserDetailsForOrderDTO userDetailsForOrderDTO = UserDetailsForOrderDTO.builder()
                .name(user.getUsername())
                .phone(user.getPhone())
                .address(user.getAddress())
                .email(user.getEmail())
                .build();

        return ResponseEntity.ok(userDetailsForOrderDTO);
    }

    // cart

    @GetMapping("/cart")
    @PreAuthorize("hasRole('CUSTOMERS')")
    public ResponseEntity<?> fetchCart(@AuthenticationPrincipal User user) {
        System.out.println("Fetching cart for user: " + user.getId());
        try {
            List<ProductDTO> productDTOS = cartService.getCart(user);
            return ResponseEntity.ok(productDTOS);
        } catch (RuntimeException e) {
            return ResponseEntity.ok(Map.of("cartItems", List.of()));
        }
    }

    // 1. POST -> http://localhost:8080/api/user/cart/add
    @PostMapping("/cart/add")
    @PreAuthorize("hasRole('CUSTOMERS')")
    public ResponseEntity<Long> cartCreate(@AuthenticationPrincipal User user,
                                           @RequestBody AddToCartRequestDTO request) {
        System.out.println("Add to cart: User ID -> " + user.getId() + " | Product -> " + request.getProductId());

        CartItem saveCartItem = cartService.cartInsert(user, request);

        System.out.println("Saved CartItem ID -> " + saveCartItem.getId());
        return ResponseEntity.ok(saveCartItem.getId());
    }

    // 2. PUT -> http://localhost:8080/api/user/cart/item/{itemId}/{quantity}
    // Changed "items" to "item" and fixed method name to cartUpdate
    @PutMapping("/cart/item/{itemId}/{quantity}")
    @PreAuthorize("hasRole('CUSTOMERS')")
    public ResponseEntity<?> cartUpdate(@PathVariable Long itemId,
                                        @PathVariable int quantity) {
        System.out.println("Updating CartItem ID -> " + itemId + " to quantity -> " + quantity);
        return cartService.updateCartItemQuantity(itemId, quantity);
    }

    // 3. DELETE -> http://localhost:8080/api/user/cart/items/{itemId}
    // Kept "items" to exactly match the React component's delete fetch URL
    @DeleteMapping("/cart/items/{itemId}")
    @PreAuthorize("hasRole('CUSTOMERS')")
    public ResponseEntity<?> cartDelete(@PathVariable Long itemId) {
        System.out.println("Deleting CartItem ID -> " + itemId);
        return ResponseEntity.ok(cartService.CartItemDelete(itemId));
    }

    // order

    @GetMapping("/order")
    @PreAuthorize("hasRole('CUSTOMERS')")
    public ResponseEntity<List<OrderResponeDTO>> getOrder(@AuthenticationPrincipal User user){

        List<Order> orders = orderService.getOrdersForUser(user);

        if(orders != null){
            System.out.println("preper order step");
            List<OrderResponeDTO> preperOrders = orderService.prepareOrder(orders);
            return ResponseEntity.ok(preperOrders);
        }

        return ResponseEntity.notFound().build();
    }

    @PostMapping("/order")
    @PreAuthorize("hasRole('CUSTOMERS')")
    public ResponseEntity<?> createOrder(@AuthenticationPrincipal User user,
                                         @RequestBody OrderRequestDTO orderRequest) { // 2. Single wrapper DTO

        Order order = orderService.createOrder(user,orderRequest);

        return ResponseEntity.ok("Order placed successfully!");
    }

    @GetMapping("/product/{id}")
    @PreAuthorize("hasRole('CUSTOMERS')")
    public ResponseEntity<ProductDTO> getFindProduct(@AuthenticationPrincipal User user,
                                                     @PathVariable Long id) {
        // 1. Fetch the single product
        Product product = productService.getProductById(id);

        // 2. Prepare the product list safely (wrapping the single product in a list)
        List<Product> singleProductList = Collections.singletonList(product);
        List<ProductDTO> productDTOList = productService.prepareProduct(user, singleProductList);

        // 3. Extract the DTO or return a 404 if not found/empty
        if (productDTOList == null || productDTOList.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // 4. Return the first element wrapped in ResponseEntity.ok()
        return ResponseEntity.ok(productDTOList.get(0));
    }
}
