package com.shroudloaded.ecommerceplatform.exception;

@SuppressWarnings("serial")
public class CartEmptyException extends RuntimeException {
	public CartEmptyException() {
		super("Cart is empty");
	}
}