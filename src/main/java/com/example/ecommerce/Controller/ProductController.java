package com.example.ecommerce.Controller;

import com.example.ecommerce.Repo.CategoryRepository;
import com.example.ecommerce.Repo.ProductRepository;
import com.example.ecommerce.Service.ProductService;
import com.example.ecommerce.dto.AddStockDTO;
import com.example.ecommerce.dto.ProductDTO;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductService productService;

    @GetMapping("/")
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        List<ProductDTO> baseProducts = productService.getAllBaseProducts();

        Object principal = SecurityContextHolder.getContext().getAuthentication() != null
                ? SecurityContextHolder.getContext().getAuthentication().getPrincipal() : null;
        User user = (principal instanceof User) ? (User) principal : null;

        List<ProductDTO> productDTOS = productService.enrichProductsWithUserCart(user, baseProducts);
        return ResponseEntity.ok(productDTOS);
    }

    // 2. GET SINGLE PRODUCT DETAILS (Public)
    // GET http://localhost:8080/api/products/5
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        System.out.println("Product fetch : " + id);
        Product product = productService.getProductById(id);
        if (product == null) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        return ResponseEntity.ok(product);
    }

    @GetMapping("/{id}/productimage")
    public ResponseEntity<byte[]> getProductImage(@PathVariable Long id){
        System.out.println("Image fetch : " + id);
        Product product = productService.ProductById(id);
        if(product == null || product.getImageData() == null) return ResponseEntity.notFound().build();

        byte[] imageFile = product.getImageData();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofHours(24)).cachePublic().mustRevalidate())
                .contentType(MediaType.valueOf(product.getContentType()))
                .body(imageFile);
    }

    // 3. ADD NEW PRODUCT (Restricted to Internal staff)
    // POST http://localhost:8080/api/products
    @PostMapping(value = "/", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'MANAGER')")
    public ResponseEntity<Product> createProduct(
            @RequestPart("product") Product product,
            @RequestPart("imageFile") MultipartFile multipartFile) throws IOException {

        // Test prints to make sure your data hits the backend cleanly!
        System.out.println("Product Data: " + product);
        System.out.println("Number of Files Uploaded: " + multipartFile);

         Product saveProductDetails = (Product) productService.saveProduct(product , multipartFile);
         return new ResponseEntity<>(saveProductDetails, HttpStatus.CREATED);

    }

    @PatchMapping("/{id}/add-stock")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'MANAGER')")
    public ResponseEntity<Product> addStock(
            @PathVariable Long id,
            @RequestBody AddStockDTO request) {
        System.out.println("product id "+id +" add stock " + request.getQuantityToAdd());
        Product updatedProduct = productService.addStock(id, request.getQuantityToAdd());
        return ResponseEntity.ok(updatedProduct);
    }

    // 4. UPDATE PRODUCT (Restricted to Internal staff)
    // PUT http://localhost:8080/api/products/5
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'MANAGER')")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id,
                                                 @RequestPart("product") Product product,
                                                 @RequestPart(value = "imageFile", required = false) MultipartFile multipartFile) throws IOException {
        Product updatedProduct = productService.updateProduct(id , product , multipartFile);
        return ResponseEntity.ok(updatedProduct);
    }

    // 5. DELETE PRODUCT (Restricted to Supervisor only)
    // DELETE http://localhost:8080/api/products/5
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok("Product deleted successfully with id: " + id);
    }
}
