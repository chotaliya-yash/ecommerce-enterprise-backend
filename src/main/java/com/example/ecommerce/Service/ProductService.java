package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.CartRepository;
import com.example.ecommerce.Repo.CategoryRepository;
import com.example.ecommerce.Repo.ProductRepository;
import com.example.ecommerce.dto.ProductDTO;
import com.example.ecommerce.model.*;
import com.example.ecommerce.model.type.Role;
import jakarta.transaction.Transactional;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Transactional
    public long getTotalProductCount() {
        return productRepository.count(); // Executes SELECT COUNT(*) FROM products
    }

    @Transactional
    public @Nullable Page<Product> AllProduct(Pageable pageable) {
        return (Page<Product>) productRepository.findAll(pageable.getSort());
    }

    @Transactional
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @Transactional
    public Product saveProduct(Product product, MultipartFile imageFile) throws IOException {

        String incomingCategoryName = product.getCategoryName();

        if (incomingCategoryName == null || incomingCategoryName.isEmpty()) {
            throw new RuntimeException("Category property cannot be empty or null.");
        }

        Category category = categoryRepository.findByName(incomingCategoryName);

        Product p = Product.builder()
                .available(product.getStock() > 0)
                .color(product.getColor())
                .price(product.getPrice())
                .category(category)
                .description(product.getDescription())
                .size(product.getSize())
                .stock(product.getStock())
                .name(product.getName())
                .imageData(imageFile.getBytes())
                .imageName(imageFile.getOriginalFilename())
                .contentType(imageFile.getContentType())
                .brand(product.getBrand())
                .build();

        Product savedProduct = productRepository.save(p);

        return savedProduct;
    }

    @Transactional
    public Product ProductById(Long id) {
        if(productRepository.existsById(id))
        {
            Optional<Product> product = productRepository.findById(id);
            return product.get();
        }
        return null;
    }

    @Transactional
    public Product updateProduct(Long id, Product productDetails, MultipartFile multipartFile) throws IOException {
        // 1. Fetch the existing product
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        String incomingCategoryName = product.getCategoryName();

        if (incomingCategoryName == null || incomingCategoryName.isEmpty()) {
            throw new RuntimeException("Category property cannot be empty or null.");
        }

        Category category = categoryRepository.findByName(incomingCategoryName);

        // 2. Update the fields
        product.setName(productDetails.getName());
        product.setPrice(productDetails.getPrice());
        product.setDescription(productDetails.getDescription());
        product.setColor(productDetails.getColor());
        product.setSize(productDetails.getSize());
        product.setAvailable(productDetails.getAvailable());
        product.setBrand(productDetails.getBrand());
        product.setCategory(category);

        product.setCategoryName(productDetails.getCategoryName());

        if (multipartFile != null && !multipartFile.isEmpty()) {
            product.setImageData(multipartFile.getBytes());
            product.setContentType(multipartFile.getContentType());
        }

        return productRepository.save(product);
    }

    @Transactional
    public List<ProductDTO> prepareProduct(User user, List<Product> products) {

        boolean isCustomer = user != null && user.getRole() == Role.CUSTOMERS;

        Map<Long, CartItem> cartItemMap = new HashMap<>();

        if (isCustomer) {
            try {
                // Using getCart(user) which handles user mapping safely
                Cart cart = cartRepository.findByUser(user).orElse(null);
                if (cart != null && cart.getCartItems() != null) {
                    cartItemMap = cart.getCartItems()
                            .stream().collect(Collectors.toMap(
                                    item -> item.getProduct().getId(),
                                    item -> item,
                                    (existing, replacement) -> existing // Handle duplicates safely
                            ));
                }
            } catch (Exception e) {
                System.out.println("No active cart found to merge: " + e.getMessage());
            }
        }

        // Effectively final map for lambda stream access
        final Map<Long, CartItem> finalCartItemMap = cartItemMap;

        // 3. Map products directly and merge cart details on the fly
        return products.stream()
                .map(product -> {
                    // Check if this product is currently in the customer's cart
                    CartItem matchedCartItem = finalCartItemMap.get(product.getId());

                    return ProductDTO.builder()
                            .id(product.getId())
                            .name(product.getName())
                            .price(product.getPrice())
                            .description(product.getDescription())
                            .stock(product.getStock())
                            .color(product.getColor())
                            .size(product.getSize())
                            .category(product.getCategoryName())
                            .available(product.getAvailable())
                            .brand(product.getBrand())
                            .cartItem(matchedCartItem != null ? matchedCartItem.getId() : null)
                            .quantity(matchedCartItem != null ? matchedCartItem.getQuantity() : null)
                            .reviews(product.getReviews().size())
                            .build();
                })
                .toList();
    }

    public List<ProductDTO> prepareProduct(List<Product> products) {
        return products.stream()
                .map(product -> ProductDTO.builder()
                        .id(product.getId())
                        .name(product.getName())
                        .price(product.getPrice())
                        .description(product.getDescription())
                        .stock(product.getStock())
                        .color(product.getColor())
                        .size(product.getSize())
                        .category(product.getCategoryName()) // Assumes getCategoryName() returns a String/Object mapped in DTO
                        .available(product.getAvailable())
                        .brand(product.getBrand())
                        .build())
                .toList();
    }

    @Transactional
    public Product addStock(Long productId, Integer quantityToAdd) {
        if (quantityToAdd == null || quantityToAdd <= 0) {
            throw new IllegalArgumentException("Quantity to add must be greater than zero.");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));

        // Increment existing stock
        int currentStock = product.getStock() != null ? product.getStock() : 0;
        product.setStock(currentStock + quantityToAdd);

        return productRepository.save(product);
    }
}
