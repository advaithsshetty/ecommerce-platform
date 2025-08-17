package com.shroudloaded.ecommerceplatform.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.exception.ResourceNotFoundException;
import com.shroudloaded.ecommerceplatform.repository.ProductRepository;
import com.shroudloaded.ecommerceplatform.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService {

	private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

	private final ProductRepository productRepository;

	public ProductServiceImpl(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Override
	public Product createProduct(Product product) {
		log.info("Creating new product: {}", product.getName());
		Product saved = productRepository.save(product);
		log.debug("Product created with ID: {}", saved.getId());
		return saved;
	}

	@Override
	public Product updateProduct(Long id, Product updated) {
		log.info("Updating product with ID: {}", id);

		return productRepository.findById(id).map(p -> {
			p.setName(updated.getName());
			p.setDescription(updated.getDescription());
			p.setPrice(updated.getPrice());
			p.setStockQuantity(updated.getStockQuantity());
			Product saved = productRepository.save(p);
			log.debug("Product updated successfully with ID: {}", saved.getId());
			return saved;
		}).orElseThrow(() -> {
			log.error("Product not found with ID: {}", id);
			return new ResourceNotFoundException("Product not found with ID: " + id);
		});
	}

	@Override
	public void deleteProduct(Long id) {
		log.info("Deleting product with ID: {}", id);
		if (!productRepository.existsById(id)) {
			log.error("Attempted to delete non-existing product ID: {}", id);
			throw new ResourceNotFoundException("Product not found with ID: " + id);
		}
		productRepository.deleteById(id);
		log.debug("Product deleted with ID: {}", id);
	}

	@Override
	public Product getProduct(Long id) {
		log.info("Fetching product with ID: {}", id);
		return productRepository.findById(id).orElseThrow(() -> {
			log.error("Product not found with ID: {}", id);
			return new ResourceNotFoundException("Product not found with ID: " + id);
		});
	}

	@Override
	public List<Product> getAllProducts() {
		log.info("Fetching all products");
		List<Product> products = (List<Product>) productRepository.findAll();
		log.debug("Total products found: {}", products.size());
		return products;
	}
}
