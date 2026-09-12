package com.example.ecommerce.Controller;

import com.example.ecommerce.Service.ReviewService;
import com.example.ecommerce.dto.CreateReviewRequestDTO;
import com.example.ecommerce.dto.ReviewResponseDTO;
import com.example.ecommerce.model.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // 1. SAVE API Endpoint
    @PostMapping
    public Object createReview(@AuthenticationPrincipal User user,
                               @Valid @RequestBody CreateReviewRequestDTO dto) {
        if(user == null){
            return new RuntimeException("You are not Login!");
        }
        dto.setUserId(user.getId());
        ReviewResponseDTO responseDTO = reviewService.createReview(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Review saved successfully",
                "data", responseDTO
        ));
    }

    // 2. FETCH API Endpoint (Paginated)
    @GetMapping("/product/{productId}")
    public ResponseEntity<Page<ReviewResponseDTO>> getReviewsByProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Page<ReviewResponseDTO> reviews = reviewService.getReviewsByProductId(productId, page, size, sortBy, sortDir);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/products")
    public ResponseEntity<Page<ReviewResponseDTO>> getAllReviews(
            @RequestParam(required = false , defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Page<ReviewResponseDTO> reviews = reviewService.getAllReviews(search, page, size, sortBy, sortDir);
        return ResponseEntity.ok(reviews);
    }

    // user Delete
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<?> deleteReview(@PathVariable Long reviewId){
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok(Map.of("message", "Review deleted successfully"));
    }

    // mutliple Delete
    @DeleteMapping("/batch")
    @PreAuthorize("hasAnyRole('SUPERVISOR', 'MANAGER')")
    public ResponseEntity<Map<String, String>> deleteMultipleReviews(@RequestBody Map<String, List<Long>> request) {
        List<Long> ids = request.get("ids");
        reviewService.deleteMultipleReviews(ids);
        return ResponseEntity.ok(Map.of("message", ids.size() + " reviews deleted successfully"));
    }
}
