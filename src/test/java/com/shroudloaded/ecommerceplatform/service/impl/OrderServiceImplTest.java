package com.shroudloaded.ecommerceplatform.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.shroudloaded.ecommerceplatform.entity.Cart;
import com.shroudloaded.ecommerceplatform.entity.CartItem;
import com.shroudloaded.ecommerceplatform.entity.Order;
import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.repository.CartRepository;
import com.shroudloaded.ecommerceplatform.repository.OrderRepository;

public class OrderServiceImplTest {

	@Mock
	private OrderRepository orderRepository;

	@Mock
	private CartRepository cartRepository;

	@InjectMocks
	private OrderServiceImpl orderService;

	private User user;
	private Product product;
	private Cart cart;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);

		user = User.builder().id(1L).username("shroudloaded").build();
		product = Product.builder().id(1L).name("Laptop").price(1000.0).build();

		CartItem cartItem = CartItem.builder().product(product).quantity(2).build();

		cart = Cart.builder().id(1L).user(user).items(new ArrayList<>(Arrays.asList(cartItem))) // ✅ Fix
				.build();
	}

	@Test
	void testPlaceOrder_Success() {
		when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
		when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Order order = orderService.placeOrder(user);

		assertNotNull(order);
		assertEquals("PENDING", order.getStatus());
		assertEquals(2000.0, order.getTotalAmount());
		assertEquals(1, order.getItems().size());

		verify(cartRepository).save(cart);
		verify(orderRepository).save(order);
	}

	@Test
	void testPlaceOrder_EmptyCart_ShouldThrowException() {
		cart.setItems(Collections.emptyList());
		when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

		RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.placeOrder(user));
		assertEquals("Cannot place order with an empty cart", ex.getMessage());

		verify(orderRepository, never()).save(any(Order.class));
	}

	@Test
	void testPlaceOrder_NoCart_ShouldThrowException() {
		when(cartRepository.findByUser(user)).thenReturn(Optional.empty());

		RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.placeOrder(user));
		assertEquals("Cart not found", ex.getMessage());

		verify(orderRepository, never()).save(any(Order.class));
	}

	@Test
	void testUpdateOrderStatus_Success() {
		Order order = Order.builder().id(1L).status("PENDING").build();

		when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
		when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Order updated = orderService.updateOrderStatus(1L, "PAID");

		assertEquals("PAID", updated.getStatus());
		verify(orderRepository).save(order);
	}

	@Test
	void testUpdateOrderStatus_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());

		RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.updateOrderStatus(99L, "PAID"));
		assertEquals("Order not found", ex.getMessage());
	}

	@Test
	void testGetOrderById_Success() {
		Order order = Order.builder().id(1L).status("PENDING").build();
		when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

		Order result = orderService.getOrderById(1L);

		assertNotNull(result);
		assertEquals(1L, result.getId());
	}

	@Test
	void testGetOrderById_NotFound() {
		when(orderRepository.findById(42L)).thenReturn(Optional.empty());

		RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.getOrderById(42L));
		assertEquals("Order not found", ex.getMessage());
	}
}
