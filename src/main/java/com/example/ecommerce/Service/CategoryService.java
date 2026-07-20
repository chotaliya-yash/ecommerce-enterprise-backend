package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.CategoryRepository;
import com.example.ecommerce.model.Category;
import jakarta.transaction.Transactional;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Transactional
    public List<Category> getCategory() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Category createCategory(String categoryName) {
        Category existingCategory = categoryRepository.findByName(categoryName);

        if (existingCategory != null) {
            throw new IllegalArgumentException("Category with name '" + categoryName + "' already exists.");
        }

        Category newCategory = new Category();
        newCategory.setName(categoryName);

        return categoryRepository.save(newCategory);
    }

    @Transactional
    public Category RenamingCategory(Long id, String categoryName) {
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product Category not found!"));

        existingCategory.setName(categoryName);

        return categoryRepository.save(existingCategory);
    }
}
