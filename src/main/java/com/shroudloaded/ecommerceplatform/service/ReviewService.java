package com.shroudloaded.ecommerceplatform.service;

import java.util.List;

import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.entity.Review;
import com.shroudloaded.ecommerceplatform.entity.User;

public interface ReviewService {
	Review addReview(User user, Product product, int rating, String comment);

	List<Review> getReviewsByProduct(Product product);
}