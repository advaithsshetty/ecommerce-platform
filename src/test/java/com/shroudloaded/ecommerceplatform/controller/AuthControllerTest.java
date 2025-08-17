package com.shroudloaded.ecommerceplatform.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shroudloaded.ecommerceplatform.config.JwtAuthFilter;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.exception.AuthenticationException;
import com.shroudloaded.ecommerceplatform.repository.UserRepository;
import com.shroudloaded.ecommerceplatform.util.JwtUtil;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@SuppressWarnings("removal")
	@MockBean
	private UserRepository userRepository;

	@SuppressWarnings("removal")
	@MockBean
	private PasswordEncoder passwordEncoder;

	@SuppressWarnings("removal")
	@MockBean
	private JwtUtil jwtUtil;

	@SuppressWarnings("removal")
	@MockBean
	private JwtAuthFilter jwtAuthFilter;

	@Autowired
	private ObjectMapper objectMapper;

	private User user;

	@BeforeEach
	void setUp() {
		user = User.builder().id(1L).username("shroudloaded").password("password123").email("okdad@mail.com")
				.role("USER").build();
	}

	@Test
	void testRegister_Success() throws Exception {
		Mockito.when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
		Mockito.when(userRepository.save(any(User.class))).thenAnswer(inv -> {
			User u = inv.getArgument(0);
			u.setId(1L);
			return u;
		});

		mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(user))).andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1L)).andExpect(jsonPath("$.username").value("shroudloaded"))
				.andExpect(jsonPath("$.password").value("encodedPassword")).andExpect(jsonPath("$.role").value("USER"));
	}

	@Test
	void testLogin_Success() throws Exception {
		user.setPassword("encodedPassword");

		Mockito.when(userRepository.findByUsername("shroudloaded")).thenReturn(Optional.of(user));
		Mockito.when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
		Mockito.when(jwtUtil.generateToken("shroudloaded")).thenReturn("jwt-token-123");

		Map<String, String> loginRequest = Map.of("username", "shroudloaded", "password", "password123");

		mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(loginRequest))).andExpect(status().isOk())
				.andExpect(jsonPath("$.token").value("jwt-token-123"));
	}

	@Test
	void testLogin_InvalidUsername() throws Exception {
		Mockito.when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

		Map<String, String> loginRequest = Map.of("username", "unknown", "password", "password123");

		mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(loginRequest))).andExpect(status().isInternalServerError())
				.andDo(result -> assertTrue(result.getResolvedException() instanceof AuthenticationException));
	}

	@Test
	void testLogin_InvalidPassword() throws Exception {
		user.setPassword("encodedPassword");

		Mockito.when(userRepository.findByUsername("shroudloaded")).thenReturn(Optional.of(user));
		Mockito.when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

		Map<String, String> loginRequest = Map.of("username", "shroudloaded", "password", "wrongPassword");

		mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(loginRequest))).andExpect(status().isInternalServerError())
				.andDo(result -> assertTrue(result.getResolvedException() instanceof AuthenticationException));
	}


}
