package com.shroudloaded.ecommerceplatform.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.exception.ResourceNotFoundException;
import com.shroudloaded.ecommerceplatform.repository.UserRepository;

class UserServiceImplTest {

	@Mock
	private UserRepository userRepository;

	@InjectMocks
	private UserServiceImpl userService;

	private User user;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		user = User.builder().id(1L).username("shroudloaded").email("sld@national.shitposting.agency")
				.password("password123").build();
	}

	@Test
	void testGetUser_Success() {
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		User result = userService.getUser(1L);

		assertNotNull(result);
		assertEquals("shroudloaded", result.getUsername());
		verify(userRepository).findById(1L);
	}

	@Test
	void testGetUser_NotFound_ThrowsException() {
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> userService.getUser(1L));

		verify(userRepository).findById(1L);
	}

	@Test
	void testGetUserByUsername_Success() {
		when(userRepository.findByUsername("shroudloaded")).thenReturn(Optional.of(user));

		User result = userService.getUserByUsername("shroudloaded");

		assertNotNull(result);
		assertEquals("sld@national.shitposting.agency", result.getEmail());
		verify(userRepository).findByUsername("shroudloaded");
	}

	@Test
	void testGetUserByUsername_NotFound_ThrowsException() {
		when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> userService.getUserByUsername("unknown"));

		verify(userRepository).findByUsername("unknown");
	}

	@Test
	void testGetAllUsers_Success() {
		User user2 = User.builder().id(2L).username("goodboy").email("good@boy.com").password("gbpsw").build();
		when(userRepository.findAll()).thenReturn(Arrays.asList(user, user2));

		List<User> results = userService.getAllUsers();

		assertEquals(2, results.size());
		assertEquals("goodboy", results.get(1).getUsername());
		verify(userRepository).findAll();
	}

	@Test
	void testGetAllUsers_EmptyList() {
		when(userRepository.findAll()).thenReturn(Arrays.asList());

		List<User> results = userService.getAllUsers();

		assertTrue(results.isEmpty());
		verify(userRepository).findAll();
	}
}
