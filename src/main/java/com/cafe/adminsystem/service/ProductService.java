package com.cafe.adminsystem.service;

import com.cafe.adminsystem.dto.request.ProductRequest;
import com.cafe.adminsystem.dto.response.ProductResponse;

import java.util.List;

public interface ProductService {
	List<ProductResponse> list(String search, Long category, Boolean available);
	ProductResponse get(Long id);
	ProductResponse create(ProductRequest request, String imagePath);
	ProductResponse update(Long id, ProductRequest request, String imagePath);
	void delete(Long id);
}

