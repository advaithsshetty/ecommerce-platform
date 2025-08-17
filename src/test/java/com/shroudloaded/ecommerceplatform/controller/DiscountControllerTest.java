package com.shroudloaded.ecommerceplatform.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shroudloaded.ecommerceplatform.config.JwtAuthFilter;
import com.shroudloaded.ecommerceplatform.entity.Discount;
import com.shroudloaded.ecommerceplatform.repository.DiscountRepository;
import com.shroudloaded.ecommerceplatform.service.DiscountService;
import com.shroudloaded.ecommerceplatform.util.JwtUtil;

@WebMvcTest(DiscountController.class)
@AutoConfigureMockMvc(addFilters = false)
class DiscountControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@SuppressWarnings("removal")
	@MockBean
	private DiscountService discountService;

	@SuppressWarnings("removal")
	@MockBean
	private DiscountRepository discountRepository;

	@Autowired
	private ObjectMapper objectMapper;

	@SuppressWarnings("removal")
	@MockBean
	private JwtUtil jwtUtil;

	@SuppressWarnings("removal")
	@MockBean
	private JwtAuthFilter jwtAuthFilter;
	private Discount discount;

	@BeforeEach
	void setUp() {
		discount = Discount.builder().id(1L).code("SAVE10").percentage(10.0).validUntil(LocalDateTime.now().plusDays(7))
				.build();
	}

	@Test
	void testValidateDiscount_Success() throws Exception {
		when(discountService.validateDiscountCode("SAVE10")).thenReturn(discount);

		mockMvc.perform(get("/api/discounts/validate/SAVE10")).andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value("SAVE10")).andExpect(jsonPath("$.percentage").value(10.0));
	}

	@Test
	void testApplyDiscount_Success() throws Exception {
		when(discountService.applyDiscount(200.0, "SAVE10")).thenReturn(180.0);

		mockMvc.perform(get("/api/discounts/apply/SAVE10").param("amount", "200.0")).andExpect(status().isOk())
				.andExpect(jsonPath("$").value(180.0));
	}

	@Test
	@WithMockUser(username = "admin", roles = { "ADMIN" })
	void testCreateDiscount_AsAdmin_Success() throws Exception {
		when(discountRepository.save(any(Discount.class))).thenReturn(discount);

		mockMvc.perform(post("/api/discounts/create").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(discount))).andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value("SAVE10")).andExpect(jsonPath("$.percentage").value(10.0));
	}

	@Test
	@WithMockUser(username = "admin", roles = { "ADMIN" })
	void testGetAllDiscounts_AsAdmin_Success() throws Exception {
		when(discountRepository.findAll()).thenReturn(List.of(discount));

		mockMvc.perform(get("/api/discounts/all")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].code").value("SAVE10"));
	}
}
