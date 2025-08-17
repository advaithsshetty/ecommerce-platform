package com.shroudloaded.ecommerceplatform.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.exception.AuthenticationException;
import com.shroudloaded.ecommerceplatform.repository.UserRepository;
import com.shroudloaded.ecommerceplatform.util.JwtUtil;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private static final Logger log = LoggerFactory.getLogger(AuthController.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;

	public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtUtil = jwtUtil;
	}

	@PostMapping("/register")
	public User register(@RequestBody User user) {
		log.info("Registering new user: {}", user.getUsername());
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		user.setRole("USER");
		User savedUser = userRepository.save(user);
		log.info("User registered successfully with ID: {}", savedUser.getId());
		return savedUser;
	}

	@PostMapping("/login")
	public Map<String, String> login(@RequestBody Map<String, String> loginRequest) {
		String username = loginRequest.get("username");
		String password = loginRequest.get("password");

		log.info("Attempting login for username: {}", username);

		User user = userRepository.findByUsername(username).orElseThrow(() -> {
			log.error("Login failed: invalid username {}", username);
			return new AuthenticationException("Invalid username or password");
		});

		if (!passwordEncoder.matches(password, user.getPassword())) {
			log.error("Login failed: invalid password for username {}", username);
			throw new AuthenticationException("Invalid username or password");
		}

		String token = jwtUtil.generateToken(user.getUsername());
		log.info("Login successful for username: {}", username);
		return Map.of("token", token);
	}
}
