package com.shroudloaded.ecommerceplatform.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.shroudloaded.ecommerceplatform.entity.Discount;

@Repository
public interface DiscountRepository extends CrudRepository<Discount, Long> {
	Optional<Discount> findByCode(String code);
}