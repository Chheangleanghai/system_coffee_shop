package com.cafe.adminsystem.mapper;

import com.cafe.adminsystem.dto.response.CategoryResponse;
import com.cafe.adminsystem.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
	public CategoryResponse toResponse(Category category) {
		return CategoryResponse.builder()
				.id(category.getId())
				.name(category.getName())
				.build();
	}
}
