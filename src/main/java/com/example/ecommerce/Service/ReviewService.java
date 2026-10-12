package com.example.ecommerce.Service;

import com.example.ecommerce.Error.ResourceNotFoundException;
import com.example.ecommerce.Repo.ProductRepository;
import com.example.ecommerce.Repo.ReviewRepository;
import com.example.ecommerce.Repo.UserRepository;
import com.example.ecommerce.dto.CreateReviewRequestDTO;
import com.example.ecommerce.dto.ReviewResponseDTO;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.Review;
import com.example.ecommerce.model.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // SAVE API Logic
    @Transactional
    @Caching(
            put = {
                    @CachePut(value = "reviews", key = "#result.id", unless = "#result == null")
            },
            evict = {
                    @CacheEvict(value = "Review_by_Product", allEntries = true),
                    @CacheEvict(value = "all_reviews", allEntries = true),
                    @CacheEvict(value = "products", allEntries = true),
                    @CacheEvict(value = "product", key = "#dto.productId")
            }
    )
    public ReviewResponseDTO createReview(CreateReviewRequestDTO dto) {
        // Fetch connected Product
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + dto.getProductId()));

        // Fetch connected User
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + dto.getUserId()));

        // Build Review Entity
        Review review = Review.builder()
                .product(product)
                .user(user)
                .review(dto.getReview())
                .starRating(dto.getStarRating())
                .build();

        Review savedReview = reviewRepository.save(review);
        return mapToDTO(savedReview);
    }

    // FETCH API Logic (Paginated)
    @Transactional
    @Cacheable(
            value = "Review_by_Product",
            key = "{#productId, #page, #size, #sortBy, #sortDir}"
    )
    public Page<ReviewResponseDTO> getReviewsByProductId(Long productId, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Review> reviewPage = reviewRepository.findByProductId(productId, pageable);

        // Map Page<Review> to Page<ReviewResponseDTO>
        return reviewPage.map(this::mapToDTO);
    }

    // Entity to DTO Mapper
    private ReviewResponseDTO mapToDTO(Review review) {
        return ReviewResponseDTO.builder()
                .id(review.getId())
                .productId(review.getProduct().getId())
                .productName(review.getProduct().getName()) // Fetching name from connected Product table
                .userId(review.getUser().getId())
                .username(review.getUser().getUsername())   // Fetching username from connected User table
                .review(review.getReview())
                .starRating(review.getStarRating())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }

    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = "Review_by_Product", allEntries = true),
                    @CacheEvict(value = "all_reviews", allEntries = true),
                    @CacheEvict(value = "products", allEntries = true),
                    @CacheEvict(value = "product", allEntries = true)
            }
    )
    public void deleteReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));

        reviewRepository.delete(review);
    }

    @Transactional
    @Cacheable(
            value = "all_reviews",
            key = "{#search, #page, #size, #sortBy, #sortDir}"
    )
    public Page<ReviewResponseDTO> getAllReviews(String search, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Review> reviewPage = reviewRepository.searchAllReviews(search, pageable);
        return reviewPage.map(this::mapToDTO);
    }

    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = "Review_by_Product", allEntries = true),
                    @CacheEvict(value = "all_reviews", allEntries = true),
                    @CacheEvict(value = "products", allEntries = true),
                    @CacheEvict(value = "product", allEntries = true)
            }
    )
    public void deleteMultipleReviews(List<Long> ids) {
        reviewRepository.deleteAllByIdInBatch(ids);
    }
}
