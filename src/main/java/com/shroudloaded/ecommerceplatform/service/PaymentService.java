package com.shroudloaded.ecommerceplatform.service;

import com.shroudloaded.ecommerceplatform.entity.Order;
import com.shroudloaded.ecommerceplatform.entity.Payment;

public interface PaymentService {
	Payment processPayment(Order order, String method, double amount);
}