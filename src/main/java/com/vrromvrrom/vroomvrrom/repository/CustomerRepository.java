package com.vrromvrrom.vroomvrrom.repository;

import com.vrromvrrom.vroomvrrom.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {}
