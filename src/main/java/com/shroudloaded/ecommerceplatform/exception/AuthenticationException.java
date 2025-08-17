package com.shroudloaded.ecommerceplatform.exception;

@SuppressWarnings("serial")
public class AuthenticationException extends RuntimeException {

	public AuthenticationException() {
		super("Authentication failed");
	}

	public AuthenticationException(String message) {
		super(message);
	}
}
