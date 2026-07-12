package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.CategoryRepository;
import com.example.ecommerce.Repo.ProductRepository;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import jakarta.transaction.Transactional;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public @Nullable Page<Product> AllProduct(Pageable pageable) {
        return (Page<Product>) productRepository.findAll(pageable.getSort());
    }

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
        product.setStock(productDetails.getStock());
        product.setColor(productDetails.getColor());
        product.setSize(productDetails.getSize());
        product.setAvailable(productDetails.getAvailable());
        product.setCategory(category);

        product.setCategoryName(productDetails.getCategoryName());

        if (multipartFile != null && !multipartFile.isEmpty()) {
            product.setImageData(multipartFile.getBytes());
            product.setContentType(multipartFile.getContentType());
        }

        return productRepository.save(product);
    }
}
