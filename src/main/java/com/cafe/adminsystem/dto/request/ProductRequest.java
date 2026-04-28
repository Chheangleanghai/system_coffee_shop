package com.cafe.adminsystem.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {
	@NotBlank
	private String name;

	private String description;

	private Long categoryId;

	private Boolean removeImage;

	@NotNull
	@DecimalMin("0.0")
	private BigDecimal price;

	@NotNull
	@DecimalMin("0.0")
	private BigDecimal discountPercent;

	@NotNull
	private Boolean isAvailable;

	@Valid
	private List<ProductSizeUpsert> sizes;

	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ProductSizeUpsert {
		@NotBlank
		private String sizeName;

		@NotNull
		@DecimalMin("0.0")
		private BigDecimal price;
	}
}

