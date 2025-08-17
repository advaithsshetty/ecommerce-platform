package com.shroudloaded.ecommerceplatform.exception;

@SuppressWarnings("serial")
public class ReviewNotFoundException extends RuntimeException {
	public ReviewNotFoundException(Long id) {
		super("Review with ID " + id + " not found");
	}
}