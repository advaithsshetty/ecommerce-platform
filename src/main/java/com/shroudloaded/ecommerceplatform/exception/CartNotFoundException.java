package com.shroudloaded.ecommerceplatform.exception;

@SuppressWarnings("serial")
public class CartNotFoundException extends RuntimeException {
	public CartNotFoundException(Long userId) {
		super("Cart for user ID " + userId + " not found");
	}
}
