package com.shroudloaded.ecommerceplatform.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.entity.Review;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.repository.ReviewRepository;
import com.shroudloaded.ecommerceplatform.service.ReviewService;

@Service
public class ReviewServiceImpl implements ReviewService {

	private static final Logger log = LoggerFactory.getLogger(ReviewServiceImpl.class);

    private final ReviewRepository reviewRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Override
    public Review addReview(User user, Product product, int rating, String comment) {
		log.info("Adding review for product ID: {} by user ID: {}", product.getId(), user.getId());

		if (rating < 1 || rating > 5) {
			log.error("Invalid rating: {}. Must be between 1 and 5.", rating);
			throw new IllegalArgumentException("Rating must be between 1 and 5");
		}

        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(rating)
                .comment(comment)
                .build();

		Review saved = reviewRepository.save(review);
		log.debug("Review saved with ID: {}", saved.getId());
		return saved;
    }

    @Override
    public List<Review> getReviewsByProduct(Product product) {
		log.info("Fetching reviews for product ID: {}", product.getId());

		List<Review> reviews = reviewRepository.findByProduct(product);

		if (reviews.isEmpty()) {
			log.warn("No reviews found for product ID: {}", product.getId());
		} else {
			log.debug("Found {} reviews for product ID: {}", reviews.size(), product.getId());
		}

		return reviews;
    }
}
