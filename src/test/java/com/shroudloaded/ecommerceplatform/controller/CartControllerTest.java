package com.shroudloaded.ecommerceplatform.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shroudloaded.ecommerceplatform.config.JwtAuthFilter;
import com.shroudloaded.ecommerceplatform.entity.Cart;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.service.CartService;
import com.shroudloaded.ecommerceplatform.service.UserService;
import com.shroudloaded.ecommerceplatform.util.JwtUtil;

@WebMvcTest(CartController.class)
@AutoConfigureMockMvc(addFilters = false)
class CartControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@SuppressWarnings("removal")
	@MockBean
	private CartService cartService;

	@SuppressWarnings("removal")
	@MockBean
	private UserService userService;

	@SuppressWarnings("removal")
	@MockBean
	private JwtAuthFilter jwtAuthFilter;

	@SuppressWarnings("removal")
	@MockBean
	private JwtUtil jwtUtil;
	@SuppressWarnings("unused")
	@Autowired
	private ObjectMapper objectMapper;

	private User user;
	private Cart cart;

	@BeforeEach
	void setUp() {
		user = User.builder().id(1L).username("shroudloaded").build();

		cart = Cart.builder().id(1L).user(user).build();

		Mockito.when(userService.getUserByUsername("shroudloaded")).thenReturn(user);
	}

	@Test
	@WithMockUser(username = "shroudloaded")
	void testGetCart() throws Exception {
		when(cartService.getCartByUser(user)).thenReturn(cart);

		mockMvc.perform(get("/api/cart")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1L));
	}

	@Test
	@WithMockUser(username = "shroudloaded")
	void testAddProductToCart() throws Exception {
		when(cartService.addProductToCart(user, 10L, 2)).thenReturn(cart);

		mockMvc.perform(post("/api/cart/add/10").param("quantity", "2").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1L));
	}

	@Test
	@WithMockUser(username = "shroudloaded")
	void testRemoveProductFromCart() throws Exception {
		when(cartService.removeProductFromCart(user, 10L)).thenReturn(cart);

		mockMvc.perform(delete("/api/cart/remove/10")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1L));
	}

	@Test
	@WithMockUser(username = "shroudloaded")
	void testClearCart() throws Exception {
		mockMvc.perform(delete("/api/cart/clear")).andExpect(status().isOk());

		verify(cartService).clearCart(user);
	}
}
