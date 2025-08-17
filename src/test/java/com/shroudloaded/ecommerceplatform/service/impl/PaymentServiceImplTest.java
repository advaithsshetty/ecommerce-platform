package com.shroudloaded.ecommerceplatform.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.shroudloaded.ecommerceplatform.entity.Order;
import com.shroudloaded.ecommerceplatform.entity.Payment;
import com.shroudloaded.ecommerceplatform.repository.OrderRepository;
import com.shroudloaded.ecommerceplatform.repository.PaymentRepository;

class PaymentServiceImplTest {

	@Mock
	private PaymentRepository paymentRepository;

	@Mock
	private OrderRepository orderRepository;

	@InjectMocks
	private PaymentServiceImpl paymentService;

	private Order order;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);

		order = Order.builder().id(1L).status("PENDING").totalAmount(100.0).build();
	}

	@Test
	void testProcessPayment_Success() {
		when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));
		when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));

		Payment result = paymentService.processPayment(order, "CREDIT_CARD", 150.0);

		assertNotNull(result);
		assertEquals("SUCCESS", result.getStatus());
		assertEquals("PAID", order.getStatus());
		assertEquals(150.0, result.getAmount());

		verify(orderRepository).save(order);

		ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
		verify(paymentRepository).save(paymentCaptor.capture());
		assertEquals("CREDIT_CARD", paymentCaptor.getValue().getMethod());
	}

	@Test
	void testProcessPayment_Failed() {
		when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));

		Payment result = paymentService.processPayment(order, "PAYPAL", 50.0);

		assertNotNull(result);
		assertEquals("FAILED", result.getStatus());
		assertEquals("PENDING", order.getStatus());
		assertEquals(50.0, result.getAmount());

		verify(orderRepository, never()).save(any(Order.class));
		verify(paymentRepository).save(result);
	}


	@Test
	void testProcessPayment_OrderAlreadyPaid_ThrowsException() {
		order.setStatus("PAID");

		assertThrows(IllegalStateException.class, () -> paymentService.processPayment(order, "CREDIT_CARD", 100.0));

		verifyNoInteractions(paymentRepository);
	}
}
