package com.shroudloaded.ecommerceplatform.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.entity.Review;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.service.ProductService;
import com.shroudloaded.ecommerceplatform.service.ReviewService;
import com.shroudloaded.ecommerceplatform.service.UserService;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

	private final ReviewService reviewService;
	private final UserService userService;
	private final ProductService productService;

	public ReviewController(ReviewService reviewService, UserService userService, ProductService productService) {
		this.reviewService = reviewService;
		this.userService = userService;
		this.productService = productService;
	}

	private User getCurrentUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return userService.getUserByUsername(authentication.getName());
	}

	@PostMapping("/product/{productId}")
	public Review addReview(@PathVariable Long productId, @RequestParam int rating, @RequestParam String comment) {

		User user = getCurrentUser();
		Product product = productService.getProduct(productId);

		return reviewService.addReview(user, product, rating, comment);
	}

	@GetMapping("/product/{productId}")
	public List<Review> getReviewsForProduct(@PathVariable Long productId) {
		Product product = productService.getProduct(productId);
		return reviewService.getReviewsByProduct(product);
	}
}
