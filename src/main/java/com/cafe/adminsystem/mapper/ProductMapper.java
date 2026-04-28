package com.cafe.adminsystem.mapper;

import com.cafe.adminsystem.dto.response.ProductResponse;
import com.cafe.adminsystem.entity.Product;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ProductMapper {
	public ProductResponse toResponse(Product p) {
		Long categoryId = p.getCategory() == null ? null : p.getCategory().getId();
		String categoryName = p.getCategory() == null ? null : p.getCategory().getName();

		return ProductResponse.builder()
				.id(p.getId())
				.name(p.getName())
				.description(p.getDescription())
				.categoryId(categoryId)
				.categoryName(categoryName)
				.image(p.getImage())
				.price(p.getPrice())
				.discountPercent(p.getDiscountPercent())
				.isAvailable(p.isAvailable())
				.sizes(p.getSizes().stream()
						.map(s -> ProductResponse.ProductSizeDto.builder()
								.id(s.getId())
								.sizeName(s.getSizeName())
								.price(s.getPrice())
								.build())
						.toList())
				.extras(p.getExtras().stream()
						.map(e -> ProductResponse.ExtraDto.builder()
								.id(e.getId())
								.name(e.getName())
								.price(e.getPrice())
								.build())
						.collect(Collectors.toSet()))
				.build();
	}
}

