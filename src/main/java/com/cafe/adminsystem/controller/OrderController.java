package com.cafe.adminsystem.controller;

import com.cafe.adminsystem.dto.request.OrderStatusUpdateRequest;
import com.cafe.adminsystem.dto.response.OrderResponse;
import com.cafe.adminsystem.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class OrderController {
	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@GetMapping
	public List<OrderResponse> list() {
		return orderService.list();
	}

	@PutMapping("/{id}/status")
	public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusUpdateRequest request) {
		return orderService.updateStatus(id, request.getStatus());
	}
}
