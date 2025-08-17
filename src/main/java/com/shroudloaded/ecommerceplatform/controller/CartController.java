package com.shroudloaded.ecommerceplatform.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shroudloaded.ecommerceplatform.entity.Cart;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.service.CartService;
import com.shroudloaded.ecommerceplatform.service.UserService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

	private final CartService cartService;
	@Autowired
	private final UserService userService;

	public CartController(CartService cartService, UserService userService) {
		this.cartService = cartService;
		this.userService = userService;
	}

	private User getCurrentUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return userService.getUserByUsername(authentication.getName());
	}

	@GetMapping
	public Cart getCart() {
		return cartService.getCartByUser(getCurrentUser());
	}

	@PostMapping("/add/{productId}")
	public Cart addProductToCart(@PathVariable Long productId, @RequestParam int quantity) {
		return cartService.addProductToCart(getCurrentUser(), productId, quantity);
	}

	@DeleteMapping("/remove/{productId}")
	public Cart removeProductFromCart(@PathVariable Long productId) {
		return cartService.removeProductFromCart(getCurrentUser(), productId);
	}

	@DeleteMapping("/clear")
	public void clearCart() {
		cartService.clearCart(getCurrentUser());
	}
}
