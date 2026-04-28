package com.cafe.adminsystem.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "buyer_name", length = 200)
	private String buyerName;

	@Column(name = "buyer_phone", length = 50)
	private String buyerPhone;

	@Column(name = "payment_method", nullable = false, length = 30)
	private String paymentMethod;

	@Column(nullable = false, length = 30)
	private String status;

	@Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal totalAmount;

	@Column(name = "bill_number", unique = true, length = 50)
	private String billNumber;

	@Builder.Default
	@Column(nullable = false, length = 3)
	private String currency = "USD";

	@Column(name = "qr_string", columnDefinition = "TEXT")
	private String qrString;

	@Column(name = "md5_hash", length = 32)
	private String md5Hash;

	@Column(name = "paid_at")
	private OffsetDateTime paidAt;

	@Column(name = "created_at", nullable = false)
	private OffsetDateTime createdAt;

	@Builder.Default
	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OrderItem> items = new ArrayList<>();
}
