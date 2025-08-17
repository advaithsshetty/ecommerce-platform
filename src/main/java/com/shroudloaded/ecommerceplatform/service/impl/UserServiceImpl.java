package com.shroudloaded.ecommerceplatform.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shroudloaded.ecommerceplatform.entity.User;
import com.shroudloaded.ecommerceplatform.exception.ResourceNotFoundException;
import com.shroudloaded.ecommerceplatform.repository.UserRepository;
import com.shroudloaded.ecommerceplatform.service.UserService;

@Service
public class UserServiceImpl implements UserService {

	private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

	private final UserRepository userRepository;

	public UserServiceImpl(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public User getUser(Long id) {
		log.info("Fetching user by ID: {}", id);
		return userRepository.findById(id).orElseThrow(() -> {
			log.error("User not found with ID: {}", id);
			return new ResourceNotFoundException("User not found with ID: " + id);
		});
	}

	public User getUserByUsername(String username) {
		log.info("Fetching user by username: {}", username);
		return userRepository.findByUsername(username).orElseThrow(() -> {
			log.error("User not found with username: {}", username);
			return new ResourceNotFoundException("User not found with username: " + username);
		});
	}

	@Override
	public List<User> getAllUsers() {
		log.info("Fetching all users");
		List<User> users = (List<User>) userRepository.findAll();
		log.debug("Found {} users", users.size());
		return users;
	}
}
