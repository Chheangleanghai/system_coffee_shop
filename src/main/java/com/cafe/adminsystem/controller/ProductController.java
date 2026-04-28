package com.cafe.adminsystem.controller;

import com.cafe.adminsystem.dto.request.ProductRequest;
import com.cafe.adminsystem.dto.response.ProductResponse;
import com.cafe.adminsystem.service.FileStorageService;
import com.cafe.adminsystem.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public class ProductController {
	private final ProductService productService;
	private final FileStorageService fileStorageService;
	private final ObjectMapper objectMapper;

	public ProductController(ProductService productService, FileStorageService fileStorageService, ObjectMapper objectMapper) {
		this.productService = productService;
		this.fileStorageService = fileStorageService;
		this.objectMapper = objectMapper;
	}

	@GetMapping
	public List<ProductResponse> list(
			@RequestParam(required = false) String search,
			@RequestParam(required = false) Long category,
			@RequestParam(required = false) Boolean available
	) {
		return productService.list(search, category, available);
	}

	@GetMapping("/{id}")
	public ProductResponse get(@PathVariable Long id) {
		return productService.get(id);
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ProductResponse create(
			@RequestPart("payload") String payload,
			@RequestPart(value = "image", required = false) MultipartFile image
	) throws Exception {
		ProductRequest request = objectMapper.readValue(payload, ProductRequest.class);
		String imagePath = fileStorageService.storeProductImage(image);
		return productService.create(request, imagePath);
	}

	@PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ProductResponse update(
			@PathVariable Long id,
			@RequestPart("payload") String payload,
			@RequestPart(value = "image", required = false) MultipartFile image
	) throws Exception {
		ProductRequest request = objectMapper.readValue(payload, ProductRequest.class);
		String imagePath = fileStorageService.storeProductImage(image);
		return productService.update(id, request, imagePath);
	}

	@DeleteMapping("/{id}")
	public void delete(@PathVariable Long id) {
		productService.delete(id);
	}
}

