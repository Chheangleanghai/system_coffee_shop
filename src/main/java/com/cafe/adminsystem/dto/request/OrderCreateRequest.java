package com.cafe.adminsystem.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreateRequest {
	private String buyerName;
	private String buyerPhone;

	@NotBlank
	private String paymentMethod; // CASH | BAKONG_QR

	@NotNull
	@Valid
	private List<Item> items;

	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Item {
		@NotNull
		private Long productId;

		@Min(1)
		private Integer quantity;

		private String sizeName;

		private Set<Long> extraIds;
	}
}
