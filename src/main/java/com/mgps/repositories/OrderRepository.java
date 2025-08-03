package com.mgps.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mgps.models.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {

	List<Order> findByVendorId(Integer vendorId);

}
