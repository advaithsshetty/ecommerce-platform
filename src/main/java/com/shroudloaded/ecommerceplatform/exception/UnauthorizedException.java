package com.shroudloaded.ecommerceplatform.exception;

@SuppressWarnings("serial")
public class UnauthorizedException extends RuntimeException {
	public UnauthorizedException() {
		super("You are not authorized to perform this action");
	}
}