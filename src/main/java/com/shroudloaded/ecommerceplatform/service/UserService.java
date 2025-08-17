package com.shroudloaded.ecommerceplatform.service;

import java.util.List;

import com.shroudloaded.ecommerceplatform.entity.User;

public interface UserService {

	User getUser(Long id);

	User getUserByUsername(String username);

	List<User> getAllUsers();
}
