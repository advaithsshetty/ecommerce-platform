package com.shroudloaded.ecommerceplatform.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shroudloaded.ecommerceplatform.config.JwtAuthFilter;
import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.service.ProductService;
import com.shroudloaded.ecommerceplatform.util.JwtUtil;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@SuppressWarnings("removal")
	@MockBean
	private ProductService productService;

	@Autowired
	private ObjectMapper objectMapper;

	private Product product;

	@SuppressWarnings("removal")
	@MockBean
	private JwtUtil jwtUtil;

	@SuppressWarnings("removal")
	@MockBean
	private JwtAuthFilter jwtAuthFilter;

	@BeforeEach
	void setUp() {
		product = Product.builder().id(1L).name("Laptop").description("Gaming Laptop").price(2000.0).stockQuantity(10)
				.build();
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void testCreateProduct_Admin_Success() throws Exception {
		when(productService.createProduct(any(Product.class))).thenReturn(product);

		mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(product))).andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1L)).andExpect(jsonPath("$.name").value("Laptop"))
				.andExpect(jsonPath("$.price").value(2000.0));
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void testUpdateProduct_Admin_Success() throws Exception {
		Product updatedProduct = Product.builder().id(1L).name("Updated Laptop").description("High-end Gaming Laptop")
				.price(2500.0).stockQuantity(8).build();

		when(productService.updateProduct(eq(1L), any(Product.class))).thenReturn(updatedProduct);

		mockMvc.perform(put("/api/products/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updatedProduct))).andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Updated Laptop")).andExpect(jsonPath("$.price").value(2500.0));
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void testDeleteProduct_Admin_Success() throws Exception {
		doNothing().when(productService).deleteProduct(1L);

		mockMvc.perform(delete("/api/products/{id}", 1L)).andExpect(status().isOk());
	}

	@Test
	void testGetProduct_PublicAccess_Success() throws Exception {
		when(productService.getProduct(1L)).thenReturn(product);

		mockMvc.perform(get("/api/products/{id}", 1L)).andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Laptop")).andExpect(jsonPath("$.price").value(2000.0));
	}

	@Test
	void testGetAllProducts_PublicAccess_Success() throws Exception {
		when(productService.getAllProducts()).thenReturn(List.of(product));

		mockMvc.perform(get("/api/products")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Laptop")).andExpect(jsonPath("$[0].price").value(2000.0));
	}
}
