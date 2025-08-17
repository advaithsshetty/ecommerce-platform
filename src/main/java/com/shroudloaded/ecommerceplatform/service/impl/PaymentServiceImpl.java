package com.shroudloaded.ecommerceplatform.service.impl;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shroudloaded.ecommerceplatform.entity.Order;
import com.shroudloaded.ecommerceplatform.entity.Payment;
import com.shroudloaded.ecommerceplatform.repository.OrderRepository;
import com.shroudloaded.ecommerceplatform.repository.PaymentRepository;
import com.shroudloaded.ecommerceplatform.service.PaymentService;

@Service
public class PaymentServiceImpl implements PaymentService {

	private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

	private final PaymentRepository paymentRepository;
	private final OrderRepository orderRepository;

	public PaymentServiceImpl(PaymentRepository paymentRepository, OrderRepository orderRepository) {
		this.paymentRepository = paymentRepository;
		this.orderRepository = orderRepository;
	}

	@Override
	public Payment processPayment(Order order, String method, double amount) {
		log.info("Processing payment for Order ID: {} | Method: {} | Amount: {}", order.getId(), method, amount);

		if ("PAID".equals(order.getStatus())) {
			log.warn("Order ID {} is already PAID. Skipping payment processing.", order.getId());
			throw new IllegalStateException("Order is already paid");
		}

		String status = amount >= order.getTotalAmount() ? "SUCCESS" : "FAILED";

		Payment payment = Payment.builder().order(order).method(method).status(status).amount(amount)
				.paymentDate(LocalDateTime.now()).build();

		if ("SUCCESS".equals(status)) {
			order.setStatus("PAID");
			orderRepository.save(order);
			log.info("Payment SUCCESS for Order ID: {} | Amount: {}", order.getId(), amount);
		} else {
			log.warn("Payment FAILED for Order ID: {} | Expected: {}, Provided: {}", order.getId(),
					order.getTotalAmount(), amount);
		}

		Payment savedPayment = paymentRepository.save(payment);
		log.debug("Payment record saved with ID: {}", savedPayment.getId());

		return savedPayment;
	}
}
