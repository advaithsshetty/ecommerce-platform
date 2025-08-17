package com.shroudloaded.ecommerceplatform.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.shroudloaded.ecommerceplatform.entity.Cart;
import com.shroudloaded.ecommerceplatform.entity.User;

@Repository
public interface CartRepository extends CrudRepository<Cart, Long> {
	Optional<Cart> findByUser(User user);
}