package com.cafe.adminsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
@Builder
@AllArgsConstructor
public class PublicOrderPaymentStatusResponse {
	/** UNPAID or PAID (Bakong transaction seen). */
	private final String paymentStatus;
	/** Order workflow status: PENDING, PAID, CANCELLED. */
	private final String orderStatus;
	private final Long orderId;
	private final String billNumber;
	private final OffsetDateTime paidAt;
}
