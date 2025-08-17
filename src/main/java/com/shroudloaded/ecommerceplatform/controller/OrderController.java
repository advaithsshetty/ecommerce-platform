package com.shroudloaded.ecommerceplatform.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shroudloaded.ecommerceplatform.entity.Order;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.service.OrderService;
import com.shroudloaded.ecommerceplatform.service.UserService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;
	private final UserService userService;

	public OrderController(OrderService orderService, UserService userService) {
		this.orderService = orderService;
		this.userService = userService;
	}

	private User getCurrentUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return userService.getUserByUsername(authentication.getName());
	}

	@PostMapping("/place")
	public Order placeOrder() {
		return orderService.placeOrder(getCurrentUser());
	}

	@GetMapping
	public List<Order> getOrdersByUser() {
		return orderService.getOrdersByUser(getCurrentUser());
	}
	/*
	 * @PutMapping("/{orderId}") public Order updateOrderStatus(@PathVariable Long
	 * orderId, @RequestParam String status) { return
	 * orderService.updateOrderStatus(orderId, status); }
	 */
}
