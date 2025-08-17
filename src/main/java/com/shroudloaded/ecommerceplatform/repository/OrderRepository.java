package com.shroudloaded.ecommerceplatform.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.shroudloaded.ecommerceplatform.entity.Order;
import com.shroudloaded.ecommerceplatform.entity.User;

@Repository
public interface OrderRepository extends CrudRepository<Order, Long> {
	List<Order> findByUser(User user);
}