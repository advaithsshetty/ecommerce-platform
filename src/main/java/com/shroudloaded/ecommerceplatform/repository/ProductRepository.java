package com.shroudloaded.ecommerceplatform.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.shroudloaded.ecommerceplatform.entity.Product;

@Repository
public interface ProductRepository extends CrudRepository<Product, Long> {
}