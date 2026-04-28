package com.cafe.adminsystem.repository;

import com.cafe.adminsystem.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}

