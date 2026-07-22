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
    public CartItem cartInsert(User user, AddToCartRequestDTO request) {
        // 1. Fetch Product
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found!"));

        // 2. Fetch or create Cart
        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        // 3. Check if this product is already in the cart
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

        // Saving parent cart cascades save/update to items
        Cart savedCart = cartRepository.save(cart);

        return savedCart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Failed to retrieve the saved cart item."));
    }

    @Transactional
    public ResponseEntity<?> updateCartItemQuantity(Long cartItemId, Integer newQuantity) {
        // 1. Validate that the quantity is valid
        if (newQuantity <= 0) {
            return ResponseEntity.badRequest().body("Quantity must be greater than 0");
        }

        // 2. Find the existing cart item
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found!"));

        // 3. Update the quantity directly
        cartItem.setQuantity(newQuantity);

        // 4. Save the item (No need to save the parent Cart since we are editing a leaf node)
        CartItem updatedItem = cartItemRepository.save(cartItem);

        return ResponseEntity.ok(updatedItem);
    }

    @Transactional
    public String CartItemDelete(Long itemId) {
        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart Product not fount!"));

        cartItemRepository.delete(cartItem);
        return "Remove From you Cart "+cartItem.getProduct().getName() ;
    }

    @Transactional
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
