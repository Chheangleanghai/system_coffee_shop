package com.cafe.adminsystem.service;

import com.cafe.adminsystem.dto.request.CategoryRequest;
import com.cafe.adminsystem.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
	List<CategoryResponse> list();
	CategoryResponse create(CategoryRequest request);
	CategoryResponse update(Long id, CategoryRequest request);
	void delete(Long id);
}

