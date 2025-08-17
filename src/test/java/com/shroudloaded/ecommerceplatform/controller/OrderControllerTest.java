package com.shroudloaded.ecommerceplatform.controller;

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
import com.shroudloaded.ecommerceplatform.entity.Order;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.service.OrderService;
import com.shroudloaded.ecommerceplatform.service.UserService;
import com.shroudloaded.ecommerceplatform.util.JwtUtil;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrderControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@SuppressWarnings("removal")
	@MockBean
	private OrderService orderService;

	@SuppressWarnings("removal")
	@MockBean
	private UserService userService;

	@SuppressWarnings("removal")
	@MockBean
	private JwtUtil jwtUtil;

	@SuppressWarnings("removal")
	@MockBean
	private JwtAuthFilter jwtAuthFilter;

	private User user;
	private Order order;

	@BeforeEach
	void setUp() {
		user = User.builder().id(1L).username("shroudloaded").email("shroud@email.com").role("USER").build();

		order = Order.builder().id(101L).user(user).status("PLACED").build();
	}

	@Test
	@WithMockUser(username = "shroudloaded", roles = "USER")
	void testPlaceOrder_Success() throws Exception {
		when(userService.getUserByUsername("shroudloaded")).thenReturn(user);
		when(orderService.placeOrder(user)).thenReturn(order);

		mockMvc.perform(post("/api/orders/place").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(101L)).andExpect(jsonPath("$.status").value("PLACED"));
	}

	@Test
	@WithMockUser(username = "shroudloaded", roles = "USER")
	void testGetOrdersByUser_Success() throws Exception {
		when(userService.getUserByUsername("shroudloaded")).thenReturn(user);
		when(orderService.getOrdersByUser(user)).thenReturn(List.of(order));

		mockMvc.perform(get("/api/orders").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(101L)).andExpect(jsonPath("$[0].status").value("PLACED"));
	}
}
