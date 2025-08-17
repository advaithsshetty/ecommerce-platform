package com.shroudloaded.ecommerceplatform.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.entity.Review;

@Repository
public interface ReviewRepository extends CrudRepository<Review, Long> {
	List<Review> findByProduct(Product product);
}