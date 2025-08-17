package com.shroudloaded.ecommerceplatform.exception;

@SuppressWarnings("serial")
public class PaymentFailedException extends RuntimeException {
	public PaymentFailedException(String reason) {
		super("Payment failed: " + reason);
	}
}