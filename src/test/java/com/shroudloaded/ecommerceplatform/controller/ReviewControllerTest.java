package com.shroudloaded.ecommerceplatform.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

import com.shroudloaded.ecommerceplatform.config.JwtAuthFilter;
import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.entity.Review;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.service.ProductService;
import com.shroudloaded.ecommerceplatform.service.ReviewService;
import com.shroudloaded.ecommerceplatform.service.UserService;
import com.shroudloaded.ecommerceplatform.util.JwtUtil;

@WebMvcTest(ReviewController.class)

@AutoConfigureMockMvc(addFilters = false)
class ReviewControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@SuppressWarnings("removal")
	@MockBean
	private ReviewService reviewService;

	@SuppressWarnings("removal")
	@MockBean
	private UserService userService;

	@SuppressWarnings("removal")
	@MockBean
	private ProductService productService;

	@SuppressWarnings("removal")
	@MockBean
	private JwtUtil jwtUtil;

	@SuppressWarnings("removal")
	@MockBean
	private JwtAuthFilter jwtAuthFilter;

	private User user;
	private Product product;
	private Review review;

	@BeforeEach
	void setUp() {
		user = User.builder().id(1L).username("shroud").email("shroud@email.com").password("password123").role("USER")
				.build();

		product = Product.builder().id(1L).name("Laptop").description("Gaming Laptop").price(2000.0).stockQuantity(10)
				.build();

		review = Review.builder().id(1L).user(user).product(product).rating(5).comment("Excellent product!").build();
	}

	@Test
	@WithMockUser(username = "shroud")
	void testAddReview_Success() throws Exception {
		when(userService.getUserByUsername("shroud")).thenReturn(user);
		when(productService.getProduct(1L)).thenReturn(product);
		when(reviewService.addReview(eq(user), eq(product), eq(5), eq("Excellent product!"))).thenReturn(review);

		mockMvc.perform(post("/api/reviews/product/{productId}", 1L).param("rating", "5")
				.param("comment", "Excellent product!").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1L))
				.andExpect(jsonPath("$.rating").value(5)).andExpect(jsonPath("$.comment").value("Excellent product!"))
				.andExpect(jsonPath("$.user.username").value("shroud"))
				.andExpect(jsonPath("$.product.name").value("Laptop"));
	}

	@Test
	void testGetReviewsForProduct_Success() throws Exception {
		when(productService.getProduct(1L)).thenReturn(product);
		when(reviewService.getReviewsByProduct(product)).thenReturn(List.of(review));

		mockMvc.perform(get("/api/reviews/product/{productId}", 1L)).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(1L)).andExpect(jsonPath("$[0].rating").value(5))
				.andExpect(jsonPath("$[0].comment").value("Excellent product!"))
				.andExpect(jsonPath("$[0].user.username").value("shroud"))
				.andExpect(jsonPath("$[0].product.name").value("Laptop"));
	}
}
