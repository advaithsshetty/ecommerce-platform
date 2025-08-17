package com.shroudloaded.ecommerceplatform.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import com.shroudloaded.ecommerceplatform.config.JwtAuthFilter;
import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.service.UserService;
import com.shroudloaded.ecommerceplatform.util.JwtUtil;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@SuppressWarnings("removal")
	@MockBean
	private UserService userService;

	@SuppressWarnings("removal")
	@MockBean
	private JwtUtil jwtUtil;

	@SuppressWarnings("removal")
	@MockBean
	private JwtAuthFilter jwtAuthFilter;

	private User user;

	@BeforeEach
	void setUp() {
		user = User.builder().id(1L).username("shroud").email("shroud@email.com").password("password123").role("USER")
				.build();
	}

	@Test
	@WithMockUser(username = "shroud")
	void testGetCurrentUser_Success() throws Exception {
		when(userService.getUserByUsername("shroud")).thenReturn(user);

		mockMvc.perform(get("/api/users/me").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("shroud"))
				.andExpect(jsonPath("$.email").value("shroud@email.com")).andExpect(jsonPath("$.role").value("USER"));
	}

	@Test
	@WithMockUser(username = "admin", roles = { "ADMIN" })
	void testGetUserById_AsAdmin_Success() throws Exception {
		when(userService.getUser(1L)).thenReturn(user);

		mockMvc.perform(get("/api/users/{id}", 1L).contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("shroud"))
				.andExpect(jsonPath("$.email").value("shroud@email.com"));
	}

	@Test
	@WithMockUser(username = "admin", roles = { "ADMIN" })
	void testGetAllUsers_AsAdmin_Success() throws Exception {
		User user2 = User.builder().id(2L).username("mrs_shroud").email("mrsshroud@email.com").password("password456")
				.role("USER").build();

		when(userService.getAllUsers()).thenReturn(List.of(user, user2));

		mockMvc.perform(get("/api/users").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].username").value("shroud"))
				.andExpect(jsonPath("$[1].username").value("mrs_shroud"));
	}
}
