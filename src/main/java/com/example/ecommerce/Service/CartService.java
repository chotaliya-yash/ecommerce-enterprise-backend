package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.CartItemRepository;
import com.example.ecommerce.Repo.CartRepository;
import com.example.ecommerce.Repo.ProductRepository;
import com.example.ecommerce.dto.AddToCartRequestDTO;
import com.example.ecommerce.dto.ProductDTO;
import com.example.ecommerce.model.Cart;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.User;
import jakarta.transaction.Transactional;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.Struct;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    @CacheEvict(value = "user_cart", key = "#user.id")
    public CartItem cartInsert(User user, AddToCartRequestDTO request) {
        // Fetch Product
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found!"));

        // Fetch or create Cart
        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        Optional<CartItem> existingItemOpt = cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst();

        CartItem targetItem;

        if (existingItemOpt.isPresent()) {
            targetItem = existingItemOpt.get();
            targetItem.setQuantity(targetItem.getQuantity() + request.getQuantity());
        } else {
            targetItem = new CartItem();
            targetItem.setProduct(product);
            targetItem.setCart(cart);
            targetItem.setQuantity(request.getQuantity());

            cart.getCartItems().add(targetItem);
        }

        Cart savedCart = cartRepository.save(cart);

        return savedCart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Failed to retrieve the saved cart item."));
    }

    @Transactional
    @CacheEvict(value = "user_cart", allEntries = true)
    public ResponseEntity<?> updateCartItemQuantity(Long cartItemId, Integer newQuantity) {
        if (newQuantity <= 0) {
            return ResponseEntity.badRequest().body("Quantity must be greater than 0");
        }

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found!"));

        cartItem.setQuantity(newQuantity);

        CartItem updatedItem = cartItemRepository.save(cartItem);

        return ResponseEntity.ok(updatedItem.getQuantity());
    }

    @Transactional
    @CacheEvict(value = "user_cart", allEntries = true)
    public String CartItemDelete(Long itemId) {
        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart Product not fount!"));

        cartItemRepository.delete(cartItem);
        return "Remove From you Cart "+cartItem.getProduct().getName() ;
    }

    @Transactional
    @Cacheable(value = "user_cart", key = "#user.id")
    public List<ProductDTO> getCart(User user) {
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Your cart is empty"));
        List<ProductDTO> productDTOS = cart.getCartItems().stream()
                .map(cartItem -> ProductDTO.builder()
                        .id(cartItem.getProduct().getId())
                        .name(cartItem.getProduct().getName())
                        .price(cartItem.getProduct().getPrice())
                        .description(cartItem.getProduct().getDescription())
                        .stock(cartItem.getProduct().getStock())
                        .color(cartItem.getProduct().getColor())
                        .size(cartItem.getProduct().getSize())
                        .category(cartItem.getProduct().getCategoryName())
                        .available(cartItem.getProduct().getAvailable())
                        .brand(cartItem.getProduct().getBrand())
                        .cartItem(cartItem.getId())
                        .quantity(cartItem.getQuantity())
                        .build()
                ).toList();
        return productDTOS;
    }
}
