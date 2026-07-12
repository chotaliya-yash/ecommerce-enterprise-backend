package com.example.ecommerce.model;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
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
    @JsonIgnore // 1. Hide the full object from the JSON output
    private Category category;

    @JsonGetter("category") // 2. Replace it with this custom property string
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
