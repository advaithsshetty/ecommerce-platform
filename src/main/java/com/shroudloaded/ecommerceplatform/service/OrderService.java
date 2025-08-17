package com.shroudloaded.ecommerceplatform.service;

import java.util.List;

import com.shroudloaded.ecommerceplatform.entity.Order;
import com.shroudloaded.ecommerceplatform.entity.User;

public interface OrderService {
	Order placeOrder(User user);

	List<Order> getOrdersByUser(User user);

	Order getOrderById(Long orderId);

	Order updateOrderStatus(Long orderId, String status);
}