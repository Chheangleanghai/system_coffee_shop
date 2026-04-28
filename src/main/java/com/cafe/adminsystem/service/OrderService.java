package com.cafe.adminsystem.service;

import com.cafe.adminsystem.dto.request.OrderCreateRequest;
import com.cafe.adminsystem.dto.response.OrderResponse;
import com.cafe.adminsystem.dto.response.PublicOrderPaymentStatusResponse;

import java.util.List;

public interface OrderService {
	OrderResponse create(OrderCreateRequest request);
	List<OrderResponse> list();
	OrderResponse updateStatus(Long id, String status);

	PublicOrderPaymentStatusResponse publicPaymentStatus(Long orderId);
}

