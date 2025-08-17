package com.shroudloaded.ecommerceplatform.exception;

@SuppressWarnings("serial")
public class OrderNotFoundException extends RuntimeException {
	public OrderNotFoundException(Long id) {
		super("Order with ID " + id + " not found");
	}
}