package com.cafe.adminsystem.controller;

import com.cafe.adminsystem.dto.request.OrderCreateRequest;
import com.cafe.adminsystem.dto.response.OrderResponse;
import com.cafe.adminsystem.dto.response.ProductResponse;
import com.cafe.adminsystem.dto.response.PublicOrderPaymentStatusResponse;
import com.cafe.adminsystem.entity.Extra;
import com.cafe.adminsystem.service.ExtraService;
import com.cafe.adminsystem.service.OrderService;
import com.cafe.adminsystem.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicController {
	private final ProductService productService;
	private final OrderService orderService;
	private final ExtraService extraService;

	public PublicController(ProductService productService, OrderService orderService, ExtraService extraService) {
		this.productService = productService;
		this.orderService = orderService;
		this.extraService = extraService;
	}

	@GetMapping("/extras")
	public List<Extra> extras() {
		return extraService.list();
	}

	@GetMapping("/products")
	public List<ProductResponse> products(
			@RequestParam(required = false) String search,
			@RequestParam(required = false) Long category,
			@RequestParam(required = false) Boolean available
	) {
		return productService.list(search, category, available == null ? Boolean.TRUE : available);
	}

	@PostMapping("/orders")
	public OrderResponse createOrder(@Valid @RequestBody OrderCreateRequest request) {
		return orderService.create(request);
	}

	@GetMapping("/orders/{id}/payment-status")
	public PublicOrderPaymentStatusResponse orderPaymentStatus(@PathVariable Long id) {
		return orderService.publicPaymentStatus(id);
	}
}

