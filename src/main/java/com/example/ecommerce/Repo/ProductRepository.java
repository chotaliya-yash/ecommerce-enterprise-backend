package com.example.ecommerce.Repo;

import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory(Category category);

    List<Product> findByNameIgnoreCaseOrBrandIgnoreCaseOrColorIgnoreCaseOrDescriptionIgnoreCase(String query, String query1, String query2, String query3);
}