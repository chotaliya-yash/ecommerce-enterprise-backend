package com.example.ecommerce.model;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "products")
@Data
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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
    @Basic(fetch = FetchType.EAGER)
    private byte[] imageData;

    private String contentType;

    private String imageName;

    private Integer stock;

    private String color;

    private String size;

    private Boolean available = true;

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
