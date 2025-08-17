package com.shroudloaded.ecommerceplatform.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.shroudloaded.ecommerceplatform.entity.Discount;
import com.shroudloaded.ecommerceplatform.repository.DiscountRepository;

class DiscountServiceImplTest {

	@Mock
	private DiscountRepository discountRepository;

	@InjectMocks
	private DiscountServiceImpl discountService;

	private Discount validDiscount;
	private Discount expiredDiscount;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);

		validDiscount = Discount.builder().id(1L).code("SAVE10").percentage(10.0)
				.validUntil(LocalDateTime.now().plusDays(1)).build();

		expiredDiscount = Discount.builder().id(2L).code("OLD50").percentage(50.0)
				.validUntil(LocalDateTime.now().minusDays(1)).build();
	}

	@Test
	void testValidateDiscountCode_Valid() {
		when(discountRepository.findByCode("SAVE10")).thenReturn(Optional.of(validDiscount));

		Discount result = discountService.validateDiscountCode("SAVE10");

		assertNotNull(result);
		assertEquals("SAVE10", result.getCode());
		assertEquals(10.0, result.getPercentage());
	}

	@Test
	void testValidateDiscountCode_Expired() {
		when(discountRepository.findByCode("OLD50")).thenReturn(Optional.of(expiredDiscount));

		RuntimeException ex = assertThrows(RuntimeException.class, () -> discountService.validateDiscountCode("OLD50"));

		assertEquals("Invalid or expired discount code", ex.getMessage());
	}

	@Test
	void testValidateDiscountCode_NotFound() {
		when(discountRepository.findByCode("INVALID")).thenReturn(Optional.empty());

		RuntimeException ex = assertThrows(RuntimeException.class,
				() -> discountService.validateDiscountCode("INVALID"));

		assertEquals("Invalid or expired discount code", ex.getMessage());
	}

	@Test
	void testApplyDiscount_Success() {
		when(discountRepository.findByCode("SAVE10")).thenReturn(Optional.of(validDiscount));

		double finalAmount = discountService.applyDiscount(200.0, "SAVE10");

		assertEquals(180.0, finalAmount, 0.01);
	}

	@Test
	void testApplyDiscount_InvalidCode() {
		when(discountRepository.findByCode("INVALID")).thenReturn(Optional.empty());

		RuntimeException ex = assertThrows(RuntimeException.class,
				() -> discountService.applyDiscount(200.0, "INVALID"));

		assertEquals("Invalid or expired discount code", ex.getMessage());
	}
}
