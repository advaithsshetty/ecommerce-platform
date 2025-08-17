package com.shroudloaded.ecommerceplatform.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import com.shroudloaded.ecommerceplatform.entity.Payment;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.service.OrderService;
import com.shroudloaded.ecommerceplatform.service.PaymentService;
import com.shroudloaded.ecommerceplatform.service.UserService;
import com.shroudloaded.ecommerceplatform.util.JwtUtil;

@WebMvcTest(PaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
class PaymentControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@SuppressWarnings("removal")
	@MockBean
	private PaymentService paymentService;

	@SuppressWarnings("removal")
	@MockBean
	private OrderService orderService;

	@SuppressWarnings("removal")
	@MockBean
	private JwtUtil jwtUtil;

	@SuppressWarnings("removal")
	@MockBean
	private JwtAuthFilter jwtAuthFilter;
	@SuppressWarnings("removal")
	@MockBean
	private UserService userService;

	private User user;
	private Order order;
	private Payment payment;

	@BeforeEach
	void setUp() {
		user = User.builder().id(1L).username("shroudloaded").email("sld@email.com").role("USER").build();

		order = Order.builder().id(101L).user(user).status("PENDING").totalAmount(500.0).build();

		payment = Payment.builder().id(1001L).order(order).method("CREDIT_CARD").amount(500.0).status("SUCCESS")
				.build();
	}

	@Test
	@WithMockUser(username = "shroudloaded", roles = "USER")
	void testProcessPayment_Success() throws Exception {
		when(userService.getUserByUsername("shroudloaded")).thenReturn(user);
		when(orderService.getOrderById(101L)).thenReturn(order);
		when(paymentService.processPayment(order, "CREDIT_CARD", 500.0)).thenReturn(payment);

		mockMvc.perform(post("/api/payments/order/{orderId}", 101L).param("method", "CREDIT_CARD")
				.param("amount", "500.0").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1001L)).andExpect(jsonPath("$.method").value("CREDIT_CARD"))
				.andExpect(jsonPath("$.status").value("SUCCESS"));
	}

	@Test
	@WithMockUser(username = "shroudloaded", roles = "USER")
	void testProcessPayment_UnauthorizedUser() throws Exception {
		User anotherUser = User.builder().id(2L).username("notshroud").build();
		order.setUser(anotherUser);

		when(userService.getUserByUsername("shroudloaded")).thenReturn(user);
		when(orderService.getOrderById(101L)).thenReturn(order);

		mockMvc.perform(post("/api/payments/order/{orderId}", 101L).param("method", "CREDIT_CARD")
				.param("amount", "500.0").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isInternalServerError());
	}
}
