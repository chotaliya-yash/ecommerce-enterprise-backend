package com.example.ecommerce.Repo;

import com.example.ecommerce.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    Page<Review> findByProductId(Long productId, Pageable pageable);

    @Query("SELECT r FROM Review r WHERE " +
            "(:search IS NULL OR LOWER(r.review) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(r.product.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(r.user.username) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Review> searchAllReviews(@Param("search") String search, Pageable pageable);
}