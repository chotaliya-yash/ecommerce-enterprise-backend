package com.example.ecommerce.model;
import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@Data
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Cacheable
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false, columnDefinition = "VARCHAR(255) DEFAULT 'Generic'")
    private String brand;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Lob
    @Column(name = "image_data")
    @Basic(fetch = FetchType.LAZY)
    private byte[] imageData;

    private String contentType;

    private String imageName;

    private Integer stock;

    private String color;

    private String size;

    private Boolean available = true;

    @JsonManagedReference(value = "product-reviews")
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    @JsonIgnore
    private Category category;

    @JsonGetter("category")
    public String getCategoryName() {
        return this.category != null ? this.category.getName() : null;
    }

    @JsonSetter("category")
    public void setCategoryName(String categoryName) {
        if (this.category == null) {
            this.category = new Category();
        }
        this.category.setName(categoryName);
    }
}
