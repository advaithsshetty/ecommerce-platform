package com.shroudloaded.ecommerceplatform.service;

import com.shroudloaded.ecommerceplatform.entity.Discount;

public interface DiscountService {
	Discount validateDiscountCode(String code);

	double applyDiscount(double amount, String code);
}