package com.shroudloaded.ecommerceplatform.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shroudloaded.ecommerceplatform.entity.Order;
import com.shroudloaded.ecommerceplatform.entity.Payment;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.service.OrderService;
import com.shroudloaded.ecommerceplatform.service.PaymentService;
import com.shroudloaded.ecommerceplatform.service.UserService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	private final PaymentService paymentService;
	private final OrderService orderService;
	private final UserService userService;

	public PaymentController(PaymentService paymentService, OrderService orderService, UserService userService) {
		this.paymentService = paymentService;
		this.orderService = orderService;
		this.userService = userService;
	}

	private User getCurrentUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return userService.getUserByUsername(authentication.getName());
	}

	@PostMapping("/order/{orderId}")
	public Payment processPayment(@PathVariable Long orderId, @RequestParam String method,
			@RequestParam double amount) {

		User currentUser = getCurrentUser();
		Order order = orderService.getOrderById(orderId);

		if (!order.getUser().getId().equals(currentUser.getId())) {
			throw new RuntimeException("You are not authorized to pay for this order");
		}

		return paymentService.processPayment(order, method, amount);
	}
}
