package com.shroudloaded.ecommerceplatform.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.shroudloaded.ecommerceplatform.entity.Cart;
import com.shroudloaded.ecommerceplatform.entity.CartItem;
import com.shroudloaded.ecommerceplatform.entity.Product;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.repository.CartRepository;
import com.shroudloaded.ecommerceplatform.repository.ProductRepository;

class CartServiceImplTest {

	@Mock
	private CartRepository cartRepository;

	@Mock
	private ProductRepository productRepository;

	@InjectMocks
	private CartServiceImpl cartService;

	private User user;
	private Cart cart;
	private Product product;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);

		user = User.builder().id(1L).username("shroudloaded").build();
		product = Product.builder().id(100L).name("Laptop").price(1200.0).build();
		cart = Cart.builder().id(10L).user(user).build();
	}

	@Test
	void testGetCartByUser_NewCartCreated() {
		when(cartRepository.findByUser(user)).thenReturn(Optional.empty());
		when(cartRepository.save(any(Cart.class))).thenReturn(cart);

		Cart result = cartService.getCartByUser(user);

		assertNotNull(result);
		assertEquals(user, result.getUser());
		verify(cartRepository).save(any(Cart.class));
	}

	@Test
	void testGetCartByUser_ExistingCart() {
		when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

		Cart result = cartService.getCartByUser(user);

		assertNotNull(result);
		assertEquals(cart, result);
		verify(cartRepository, never()).save(any(Cart.class));
	}

	@Test
	void testAddProductToCart_NewItem() {
		when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
		when(productRepository.findById(100L)).thenReturn(Optional.of(product));
		when(cartRepository.save(any(Cart.class))).thenReturn(cart);

		Cart result = cartService.addProductToCart(user, 100L, 2);

		assertNotNull(result);
		assertEquals(1, result.getItems().size());
		CartItem item = result.getItems().get(0);
		assertEquals(product, item.getProduct());
		assertEquals(2, item.getQuantity());
	}

	@Test
	void testAddProductToCart_UpdateQuantity() {
		CartItem existingItem = CartItem.builder().cart(cart).product(product).quantity(1).build();
		cart.getItems().add(existingItem);

		when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
		when(productRepository.findById(100L)).thenReturn(Optional.of(product));
		when(cartRepository.save(any(Cart.class))).thenReturn(cart);

		Cart result = cartService.addProductToCart(user, 100L, 3);

		assertEquals(1, result.getItems().size());
		assertEquals(4, result.getItems().get(0).getQuantity());
	}

	@Test
	void testAddProductToCart_ProductNotFound() {
		when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
		when(productRepository.findById(100L)).thenReturn(Optional.empty());

		RuntimeException ex = assertThrows(RuntimeException.class, () -> cartService.addProductToCart(user, 100L, 2));

		assertEquals("Product not found", ex.getMessage());
	}

	@Test
	void testRemoveProductFromCart_ProductExists() {
		CartItem item = CartItem.builder().cart(cart).product(product).quantity(1).build();
		cart.getItems().add(item);

		when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
		when(cartRepository.save(cart)).thenReturn(cart);

		Cart result = cartService.removeProductFromCart(user, product.getId());

		assertTrue(result.getItems().isEmpty());
	}

	@Test
	void testRemoveProductFromCart_ProductNotInCart() {
		when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
		when(cartRepository.save(cart)).thenReturn(cart);

		Cart result = cartService.removeProductFromCart(user, 200L);

		assertTrue(result.getItems().isEmpty());
	}

	@Test
	void testClearCart() {
		cart.getItems().add(CartItem.builder().cart(cart).product(product).quantity(5).build());

		when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
		when(cartRepository.save(cart)).thenReturn(cart);

		cartService.clearCart(user);

		assertTrue(cart.getItems().isEmpty());
	}
}
