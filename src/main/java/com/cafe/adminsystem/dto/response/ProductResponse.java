package com.cafe.adminsystem.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Getter
@Builder
public class ProductResponse {
	private final Long id;
	private final String name;
	private final String description;
	private final Long categoryId;
	private final String categoryName;
	private final String image;
	private final BigDecimal price;
	private final BigDecimal discountPercent;
	@JsonProperty("isAvailable")
	private final boolean isAvailable;
	private final List<ProductSizeDto> sizes;
	private final Set<ExtraDto> extras;

	@Getter
	@Builder
	public static class ProductSizeDto {
		private final Long id;
		private final String sizeName;
		private final BigDecimal price;
	}

	@Getter
	@Builder
	public static class ExtraDto {
		private final Long id;
		private final String name;
		private final BigDecimal price;
	}
}

