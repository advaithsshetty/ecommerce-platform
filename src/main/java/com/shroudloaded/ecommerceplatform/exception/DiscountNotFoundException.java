package com.shroudloaded.ecommerceplatform.exception;

@SuppressWarnings("serial")
public class DiscountNotFoundException extends RuntimeException {
	public DiscountNotFoundException(String code) {
		super("Discount code " + code + " not found or expired");
	}
}