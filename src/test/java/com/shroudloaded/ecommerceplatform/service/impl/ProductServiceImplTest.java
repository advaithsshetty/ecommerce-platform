package com.shroudloaded.ecommerceplatform.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.exception.ResourceNotFoundException;
import com.shroudloaded.ecommerceplatform.repository.ProductRepository;

class ProductServiceImplTest {

	@Mock
	private ProductRepository productRepository;

	@InjectMocks
	private ProductServiceImpl productService;

	private Product product;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		product = Product.builder().id(1L).name("Laptop").description("Gaming Laptop").price(1500.0).stockQuantity(10)
				.build();
	}

	@Test
	void testCreateProduct_Success() {
		when(productRepository.save(product)).thenReturn(product);

		Product result = productService.createProduct(product);

		assertNotNull(result);
		assertEquals("Laptop", result.getName());
		verify(productRepository).save(product);
	}

	@Test
	void testUpdateProduct_Success() {
		Product updated = Product.builder().name("Updated Laptop").description("Updated Desc").price(2000.0)
				.stockQuantity(5).build();

		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Product result = productService.updateProduct(1L, updated);

		assertNotNull(result);
		assertEquals("Updated Laptop", result.getName());
		assertEquals(2000.0, result.getPrice());
		verify(productRepository).findById(1L);
		verify(productRepository).save(product);
	}

	@Test
	void testUpdateProduct_NotFound_ThrowsException() {
		when(productRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> productService.updateProduct(1L, product));

		verify(productRepository).findById(1L);
		verify(productRepository, never()).save(any(Product.class));
	}

	@Test
	void testDeleteProduct_Success() {
		when(productRepository.existsById(1L)).thenReturn(true);

		productService.deleteProduct(1L);

		verify(productRepository).existsById(1L);
		verify(productRepository).deleteById(1L);
	}

	@Test
	void testDeleteProduct_NotFound_ThrowsException() {
		when(productRepository.existsById(1L)).thenReturn(false);

		assertThrows(ResourceNotFoundException.class, () -> productService.deleteProduct(1L));

		verify(productRepository).existsById(1L);
		verify(productRepository, never()).deleteById(anyLong());
	}

	@Test
	void testGetProduct_Success() {
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));

		Product result = productService.getProduct(1L);

		assertNotNull(result);
		assertEquals("Laptop", result.getName());
		verify(productRepository).findById(1L);
	}

	@Test
	void testGetProduct_NotFound_ThrowsException() {
		when(productRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> productService.getProduct(1L));

		verify(productRepository).findById(1L);
	}

	@Test
	void testGetAllProducts_Success() {
		Product p2 = Product.builder().id(2L).name("Phone").price(800.0).stockQuantity(20).build();

		when(productRepository.findAll()).thenReturn(Arrays.asList(product, p2));

		List<Product> results = productService.getAllProducts();

		assertEquals(2, results.size());
		assertEquals("Phone", results.get(1).getName());
		verify(productRepository).findAll();
	}
}
