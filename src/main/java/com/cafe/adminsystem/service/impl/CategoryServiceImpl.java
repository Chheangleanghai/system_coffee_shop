package com.cafe.adminsystem.service.impl;

import com.cafe.adminsystem.dto.request.CategoryRequest;
import com.cafe.adminsystem.dto.response.CategoryResponse;
import com.cafe.adminsystem.entity.Category;
import com.cafe.adminsystem.exception.ApiException;
import com.cafe.adminsystem.mapper.CategoryMapper;
import com.cafe.adminsystem.repository.CategoryRepository;
import com.cafe.adminsystem.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {
	private final CategoryRepository categoryRepository;
	private final CategoryMapper categoryMapper;

	public CategoryServiceImpl(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
		this.categoryRepository = categoryRepository;
		this.categoryMapper = categoryMapper;
	}

	@Override
	public List<CategoryResponse> list() {
		return categoryRepository.findAll().stream()
				.sorted(Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER))
				.map(categoryMapper::toResponse)
				.toList();
	}

	@Override
	public CategoryResponse create(CategoryRequest request) {
		if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
			throw new ApiException(HttpStatus.CONFLICT, "Category already exists");
		}
		Category c = Category.builder()
				.name(request.getName().trim())
				.createdAt(OffsetDateTime.now())
				.build();
		c = categoryRepository.save(c);
		return categoryMapper.toResponse(c);
	}

	@Override
	public CategoryResponse update(Long id, CategoryRequest request) {
		Category c = categoryRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
		c.setName(request.getName().trim());
		c = categoryRepository.save(c);
		return categoryMapper.toResponse(c);
	}

	@Override
	public void delete(Long id) {
		if (!categoryRepository.existsById(id)) {
			throw new ApiException(HttpStatus.NOT_FOUND, "Category not found");
		}
		categoryRepository.deleteById(id);
	}
}

