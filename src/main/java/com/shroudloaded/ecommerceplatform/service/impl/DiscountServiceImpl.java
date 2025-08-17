package com.shroudloaded.ecommerceplatform.service.impl;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shroudloaded.ecommerceplatform.entity.Discount;
import com.shroudloaded.ecommerceplatform.repository.DiscountRepository;
import com.shroudloaded.ecommerceplatform.service.DiscountService;

@Service
public class DiscountServiceImpl implements DiscountService {

	private static final Logger log = LoggerFactory.getLogger(DiscountServiceImpl.class);

	private final DiscountRepository discountRepository;

	public DiscountServiceImpl(DiscountRepository discountRepository) {
		this.discountRepository = discountRepository;
	}

	@Override
	public Discount validateDiscountCode(String code) {
		log.info("Validating discount code: {}", code);

		return discountRepository.findByCode(code).filter(d -> {
			boolean valid = d.getValidUntil().isAfter(LocalDateTime.now());
			if (!valid) {
				log.warn("Discount code {} is expired. Valid until: {}", code, d.getValidUntil());
			}
			return valid;
		}).orElseThrow(() -> {
			log.error("Invalid or expired discount code: {}", code);
			return new RuntimeException("Invalid or expired discount code");
		});
	}

	@Override
	public double applyDiscount(double amount, String code) {
		log.info("Applying discount code {} to amount {}", code, amount);

		Discount discount = validateDiscountCode(code);
		double finalAmount = amount - (amount * discount.getPercentage() / 100);

		log.debug("Discount applied: {}% off. Original amount: {}, Final amount: {}", discount.getPercentage(), amount,
				finalAmount);

		return finalAmount;
	}
}
