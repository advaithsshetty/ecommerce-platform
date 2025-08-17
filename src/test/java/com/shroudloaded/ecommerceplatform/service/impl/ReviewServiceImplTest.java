package com.shroudloaded.ecommerceplatform.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.entity.Review;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.repository.ReviewRepository;

class ReviewServiceImplTest {

	@Mock
	private ReviewRepository reviewRepository;

	@InjectMocks
	private ReviewServiceImpl reviewService;

	private User user;
	private Product product;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);

		user = User.builder().id(1L).username("testuser").build();
		product = Product.builder().id(10L).name("Laptop").build();
	}

	@Test
	void testAddReview_Success() {
		Review review = Review.builder().id(100L).user(user).product(product).rating(5).comment("Great product")
				.build();

		when(reviewRepository.save(any(Review.class))).thenReturn(review);

		Review result = reviewService.addReview(user, product, 5, "Great product");

		assertNotNull(result);
		assertEquals(5, result.getRating());
		assertEquals("Great product", result.getComment());
		assertEquals(user, result.getUser());
		assertEquals(product, result.getProduct());

		verify(reviewRepository).save(any(Review.class));
	}

	@Test
	void testAddReview_InvalidRating_ThrowsException() {
		assertThrows(IllegalArgumentException.class, () -> reviewService.addReview(user, product, 6, "Too high"));

		assertThrows(IllegalArgumentException.class, () -> reviewService.addReview(user, product, 0, "Too low"));

		verifyNoInteractions(reviewRepository);
	}

	@Test
	void testGetReviewsByProduct_WithResults() {
		Review r1 = Review.builder().id(1L).user(user).product(product).rating(4).comment("Good").build();
		Review r2 = Review.builder().id(2L).user(user).product(product).rating(5).comment("Excellent").build();

		when(reviewRepository.findByProduct(product)).thenReturn(Arrays.asList(r1, r2));

		List<Review> results = reviewService.getReviewsByProduct(product);

		assertEquals(2, results.size());
		assertEquals(4, results.get(0).getRating());
		assertEquals(5, results.get(1).getRating());

		verify(reviewRepository).findByProduct(product);
	}

	@Test
	void testGetReviewsByProduct_NoResults() {
		when(reviewRepository.findByProduct(product)).thenReturn(Collections.emptyList());

		List<Review> results = reviewService.getReviewsByProduct(product);

		assertTrue(results.isEmpty());

		verify(reviewRepository).findByProduct(product);
	}
}
