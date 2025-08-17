package com.shroudloaded.ecommerceplatform.exception;

@SuppressWarnings("serial")
public class UserNotFoundException extends RuntimeException {
	public UserNotFoundException(Long id) {
		super("User with ID " + id + " not found");
	}
}