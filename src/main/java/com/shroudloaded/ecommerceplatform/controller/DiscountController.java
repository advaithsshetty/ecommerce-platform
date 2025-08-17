package com.shroudloaded.ecommerceplatform.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shroudloaded.ecommerceplatform.entity.Discount;
import com.shroudloaded.ecommerceplatform.repository.DiscountRepository;
import com.shroudloaded.ecommerceplatform.service.DiscountService;

@RestController
@RequestMapping("/api/discounts")
public class DiscountController {

	private static final Logger log = LoggerFactory.getLogger(DiscountController.class);

	private final DiscountService discountService;
	private final DiscountRepository discountRepository;

	public DiscountController(DiscountService discountService, DiscountRepository discountRepository) {
		this.discountService = discountService;
		this.discountRepository = discountRepository;
	}

	@GetMapping("/validate/{code}")
	public Discount validateDiscount(@PathVariable String code) {
		log.info("Validating discount code: {}", code);
		return discountService.validateDiscountCode(code);
	}

	@GetMapping("/apply/{code}")
	public double applyDiscount(@PathVariable String code, @RequestParam double amount) {
		log.info("Applying discount code: {} to amount: {}", code, amount);
		return discountService.applyDiscount(amount, code);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/create")
	public Discount createDiscount(@RequestBody Discount discount) {
		log.info("Admin creating discount code: {}", discount.getCode());
		return discountRepository.save(discount);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/all")
	public List<Discount> getAllDiscounts() {
		log.info("Admin fetching all discount codes");
		return (List<Discount>) discountRepository.findAll();
	}
}
