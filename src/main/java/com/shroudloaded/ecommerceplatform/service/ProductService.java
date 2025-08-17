package com.shroudloaded.ecommerceplatform.service;

import java.util.List;

import com.shroudloaded.ecommerceplatform.entity.Product;

public interface ProductService {
	Product createProduct(Product product);

	Product updateProduct(Long id, Product product);

	void deleteProduct(Long id);

	Product getProduct(Long id);

	List<Product> getAllProducts();
}