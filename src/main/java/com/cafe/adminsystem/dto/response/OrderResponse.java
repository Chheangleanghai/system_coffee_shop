package com.cafe.adminsystem.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Builder
public class OrderResponse {
	private final Long id;
	private final String buyerName;
	private final String buyerPhone;
	private final String paymentMethod;
	private final String status;
	private final BigDecimal totalAmount;
	private final OffsetDateTime createdAt;
	private final OffsetDateTime paidAt;
	private final String billNumber;
	private final String qrContent; // KHQR payload for BAKONG_QR
	private final List<Item> items;

	@Getter
	@Builder
	public static class Item {
		private final Long productId;
		private final String productName;
		private final String sizeName;
		private final Integer quantity;
		private final BigDecimal unitPrice;
		private final BigDecimal lineTotal;
		private final List<Extra> extras;
	}

	@Getter
	@Builder
	public static class Extra {
		private final Long id;
		private final String name;
		private final BigDecimal price;
	}
}
