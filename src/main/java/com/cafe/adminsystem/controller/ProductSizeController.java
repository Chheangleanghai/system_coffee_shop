package com.cafe.adminsystem.controller;

import com.cafe.adminsystem.dto.request.ProductSizeRequest;
import com.cafe.adminsystem.entity.ProductSize;
import com.cafe.adminsystem.service.ProductSizeService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/product-sizes")
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public class ProductSizeController {
	private final ProductSizeService productSizeService;

	public ProductSizeController(ProductSizeService productSizeService) {
		this.productSizeService = productSizeService;
	}

	@PostMapping
	public ProductSize create(@Valid @RequestBody ProductSizeRequest request) {
		return productSizeService.create(request);
	}

	@PutMapping("/{id}")
	public ProductSize update(@PathVariable Long id, @Valid @RequestBody ProductSizeRequest request) {
		return productSizeService.update(id, request);
	}

	@DeleteMapping("/{id}")
	public void delete(@PathVariable Long id) {
		productSizeService.delete(id);
	}
}

