package com.example.ecommerce.Controller;

import com.example.ecommerce.Service.CategoryService;
import com.example.ecommerce.dto.CategoryRequestDTO;
import com.example.ecommerce.model.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/")
//    @PreAuthorize("hasAnyRole('SUPERVISOR' , 'CUSTOMERS')")
    public ResponseEntity<?> getCategory(){
        return ResponseEntity.ok(categoryService.getCategory());
    }

    @PostMapping("/")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<?> createCategory(@RequestBody CategoryRequestDTO categoryRequestDTO) {
        try {
            Category newCategory = categoryService.createCategory(categoryRequestDTO.getCategoryName().trim());
            return new ResponseEntity<>(newCategory, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred");
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity RenamingCategory(
            @PathVariable Long id,
            @RequestBody CategoryRequestDTO categoryRequestDTO){
        try{
            if(categoryRequestDTO.getCategoryName().isEmpty()) throw new RuntimeException("Category Name is empty!");

            Category category = categoryService.RenamingCategory(id , categoryRequestDTO.getCategoryName());

            return ResponseEntity.ok(category);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
