package com.shroudloaded.ecommerceplatform.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.shroudloaded.ecommerceplatform.entity.Payment;

@Repository
public interface PaymentRepository extends CrudRepository<Payment, Long> {
}