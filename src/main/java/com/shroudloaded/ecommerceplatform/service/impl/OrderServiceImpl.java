package com.shroudloaded.ecommerceplatform.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shroudloaded.ecommerceplatform.entity.Cart;
import com.shroudloaded.ecommerceplatform.entity.Order;
import com.shroudloaded.ecommerceplatform.entity.OrderItem;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.repository.CartRepository;
import com.shroudloaded.ecommerceplatform.repository.OrderRepository;
import com.shroudloaded.ecommerceplatform.service.OrderService;

@Service
public class OrderServiceImpl implements OrderService {

	private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

	private final OrderRepository orderRepository;
	private final CartRepository cartRepository;

	public OrderServiceImpl(OrderRepository orderRepository, CartRepository cartRepository) {
		this.orderRepository = orderRepository;
		this.cartRepository = cartRepository;
	}

	@Override
	public Order placeOrder(User user) {
		log.info("Placing order for user: {}", user.getUsername());

		Cart cart = cartRepository.findByUser(user).orElseThrow(() -> {
			log.error("Cart not found for user: {}", user.getUsername());
			return new RuntimeException("Cart not found");
		});

		if (cart.getItems() == null || cart.getItems().isEmpty()) {
			log.warn("Attempted to place order with an empty cart for user {}", user.getUsername());
			throw new RuntimeException("Cannot place order with an empty cart");
		}

		List<OrderItem> items = cart.getItems().stream().map(ci -> OrderItem.builder().product(ci.getProduct())
				.quantity(ci.getQuantity()).price(ci.getProduct().getPrice()).build()).collect(Collectors.toList());

		double total = items.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
		log.debug("Calculated total order amount for user {}: {}", user.getUsername(), total);

		Order order = Order.builder().user(user).items(items).status("PENDING").totalAmount(total)
				.orderDate(LocalDateTime.now()).build();

		cart.getItems().clear();
		cartRepository.save(cart);

		log.info("Order placed successfully for user {} with total amount {}", user.getUsername(), total);
		return orderRepository.save(order);
	}

	@Override
	public List<Order> getOrdersByUser(User user) {
		log.info("Fetching orders for user: {}", user.getUsername());
		return orderRepository.findByUser(user);
	}

	@Override
	public Order updateOrderStatus(Long orderId, String status) {
		log.info("Updating order {} to status {}", orderId, status);

		return orderRepository.findById(orderId).map(o -> {
			o.setStatus(status);
			Order updated = orderRepository.save(o);
			log.info("Order {} updated to status {}", orderId, status);
			return updated;
		}).orElseThrow(() -> {
			log.error("Order not found with ID {}", orderId);
			return new RuntimeException("Order not found");
		});
	}

	@Override
	public Order getOrderById(Long orderId) {
		log.info("Fetching order with ID {}", orderId);
		return orderRepository.findById(orderId).orElseThrow(() -> {
			log.error("Order not found with ID {}", orderId);
			return new RuntimeException("Order not found");
		});
	}
}
