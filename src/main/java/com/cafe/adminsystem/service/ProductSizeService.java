package com.cafe.adminsystem.service;

import com.cafe.adminsystem.dto.request.ProductSizeRequest;
import com.cafe.adminsystem.entity.ProductSize;

public interface ProductSizeService {
	ProductSize create(ProductSizeRequest request);
	ProductSize update(Long id, ProductSizeRequest request);
	void delete(Long id);
}

