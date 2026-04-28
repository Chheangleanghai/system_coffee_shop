package com.cafe.adminsystem.service.impl;

import com.cafe.adminsystem.dto.request.OrderCreateRequest;
import com.cafe.adminsystem.dto.response.PublicOrderPaymentStatusResponse;
import com.cafe.adminsystem.dto.response.OrderResponse;
import com.cafe.adminsystem.entity.Extra;
import com.cafe.adminsystem.entity.Order;
import com.cafe.adminsystem.entity.OrderItem;
import com.cafe.adminsystem.entity.OrderItemExtra;
import com.cafe.adminsystem.entity.Product;
import com.cafe.adminsystem.entity.ProductSize;
import com.cafe.adminsystem.entity.User;
import com.cafe.adminsystem.exception.ApiException;
import com.cafe.adminsystem.repository.ExtraRepository;
import com.cafe.adminsystem.repository.OrderRepository;
import com.cafe.adminsystem.repository.ProductRepository;
import com.cafe.adminsystem.repository.UserRepository;
import com.cafe.adminsystem.service.BakongService;
import com.cafe.adminsystem.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class OrderServiceImpl implements OrderService {
	private final OrderRepository orderRepository;
	private final ProductRepository productRepository;
	private final ExtraRepository extraRepository;
	private final UserRepository userRepository;
	private final BakongService bakongService;

	public OrderServiceImpl(
			OrderRepository orderRepository,
			ProductRepository productRepository,
			ExtraRepository extraRepository,
			UserRepository userRepository,
			BakongService bakongService
	) {
		this.orderRepository = orderRepository;
		this.productRepository = productRepository;
		this.extraRepository = extraRepository;
		this.userRepository = userRepository;
		this.bakongService = bakongService;
	}

	@Override
	@Transactional
	public OrderResponse create(OrderCreateRequest request) {
		String payment = request.getPaymentMethod().trim().toUpperCase(Locale.ROOT);
		if (!payment.equals("CASH") && !payment.equals("BAKONG_QR")) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "paymentMethod must be CASH or BAKONG_QR");
		}

		OrderContact contact = resolveOrderContact(request);

		Order order = Order.builder()
				.buyerName(contact.buyerName())
				.buyerPhone(contact.buyerPhone())
				.paymentMethod(payment)
				.status("PENDING")
				.createdAt(OffsetDateTime.now())
				.totalAmount(BigDecimal.ZERO)
				.currency("USD")
				.build();

		BigDecimal total = BigDecimal.ZERO;

		for (OrderCreateRequest.Item reqItem : request.getItems()) {
			Product product = productRepository.findById(reqItem.getProductId())
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found: " + reqItem.getProductId()));
			if (!product.isAvailable()) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "Product not available: " + product.getName());
			}

			int qty = reqItem.getQuantity() == null ? 1 : reqItem.getQuantity();
			if (qty < 1) qty = 1;

			BigDecimal unit = resolveUnitPrice(product, reqItem.getSizeName());
			BigDecimal extrasTotal = BigDecimal.ZERO;

			OrderItem item = OrderItem.builder()
					.order(order)
					.product(product)
					.productName(product.getName())
					.sizeName(trimToNull(reqItem.getSizeName()))
					.unitPrice(unit)
					.quantity(qty)
					.build();

			if (reqItem.getExtraIds() != null && !reqItem.getExtraIds().isEmpty()) {
				List<Extra> extras = extraRepository.findAllById(reqItem.getExtraIds());
				for (Extra extra : extras) {
					OrderItemExtra oie = OrderItemExtra.builder()
							.orderItem(item)
							.extra(extra)
							.extraName(extra.getName())
							.extraPrice(extra.getPrice())
							.build();
					oie.getId().setExtraId(extra.getId());
					item.getExtras().add(oie);
					extrasTotal = extrasTotal.add(extra.getPrice());
				}
			}

			BigDecimal line = unit.add(extrasTotal).multiply(BigDecimal.valueOf(qty));
			item.setLineTotal(line);
			total = total.add(line);

			order.getItems().add(item);
		}

		order.setTotalAmount(total);
		order = orderRepository.save(order);

		if (payment.equals("BAKONG_QR")) {
			String billNumber = "INV-" + order.getId();
			BakongService.GeneratedKhqr khqr = bakongService.generateMerchantPayment(billNumber, total, order.getCurrency());
			order.setBillNumber(billNumber);
			order.setQrString(khqr.qr());
			order.setMd5Hash(khqr.md5());
			order = orderRepository.save(order);
		}

		return toResponse(order, payment.equals("BAKONG_QR") ? order.getQrString() : null);
	}

	@Override
	@Transactional(readOnly = true)
	public List<OrderResponse> list() {
		return orderRepository.findAll().stream()
				.sorted(Comparator.comparing(Order::getCreatedAt).reversed())
				.map(o -> toResponse(o, null))
				.toList();
	}

	@Override
	@Transactional
	public OrderResponse updateStatus(Long id, String status) {
		String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
		Set<String> allowed = Set.of("PENDING", "PAID", "CANCELLED");
		if (!allowed.contains(normalized)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "status must be PENDING, PAID, or CANCELLED");
		}

		Order order = orderRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
		order.setStatus(normalized);
		order.setPaidAt("PAID".equals(normalized) ? OffsetDateTime.now() : null);
		order = orderRepository.save(order);
		return toResponse(order, null);
	}

	@Override
	@Transactional
	public PublicOrderPaymentStatusResponse publicPaymentStatus(Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
		if (!"BAKONG_QR".equals(order.getPaymentMethod())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Order is not a Bakong QR payment");
		}
		if ("PAID".equals(order.getStatus())) {
			return PublicOrderPaymentStatusResponse.builder()
					.paymentStatus("PAID")
					.orderStatus(order.getStatus())
					.orderId(order.getId())
					.billNumber(order.getBillNumber())
					.paidAt(order.getPaidAt())
					.build();
		}
		if (order.getMd5Hash() == null || order.getMd5Hash().isBlank()) {
			return PublicOrderPaymentStatusResponse.builder()
					.paymentStatus("UNPAID")
					.orderStatus(order.getStatus())
					.orderId(order.getId())
					.billNumber(order.getBillNumber())
					.paidAt(order.getPaidAt())
					.build();
		}
		if (bakongService.checkPaidByMd5(order.getMd5Hash())) {
			order.setStatus("PAID");
			if (order.getPaidAt() == null) {
				order.setPaidAt(OffsetDateTime.now());
			}
			orderRepository.save(order);
			return PublicOrderPaymentStatusResponse.builder()
					.paymentStatus("PAID")
					.orderStatus("PAID")
					.orderId(order.getId())
					.billNumber(order.getBillNumber())
					.paidAt(order.getPaidAt())
					.build();
		}
		return PublicOrderPaymentStatusResponse.builder()
				.paymentStatus("UNPAID")
				.orderStatus(order.getStatus())
				.orderId(order.getId())
				.billNumber(order.getBillNumber())
				.paidAt(order.getPaidAt())
				.build();
	}

	private BigDecimal resolveUnitPrice(Product product, String sizeName) {
		String s = trimToNull(sizeName);
		if (s == null) {
			return product.getPrice();
		}
		for (ProductSize ps : product.getSizes()) {
			if (ps.getSizeName() != null && ps.getSizeName().equalsIgnoreCase(s)) {
				return ps.getPrice();
			}
		}
		return product.getPrice();
	}

	private OrderResponse toResponse(Order order, String qrContent) {
		return OrderResponse.builder()
				.id(order.getId())
				.buyerName(order.getBuyerName())
				.buyerPhone(order.getBuyerPhone())
				.paymentMethod(order.getPaymentMethod())
				.status(order.getStatus())
				.totalAmount(order.getTotalAmount())
				.createdAt(order.getCreatedAt())
				.paidAt(order.getPaidAt())
				.billNumber(order.getBillNumber())
				.qrContent(qrContent)
				.items(order.getItems().stream().map(oi -> OrderResponse.Item.builder()
						.productId(oi.getProduct().getId())
						.productName(oi.getProductName())
						.sizeName(oi.getSizeName())
						.quantity(oi.getQuantity())
						.unitPrice(oi.getUnitPrice())
						.lineTotal(oi.getLineTotal())
						.extras(oi.getExtras().stream().map(e -> OrderResponse.Extra.builder()
								.id(e.getExtra().getId())
								.name(e.getExtraName())
								.price(e.getExtraPrice())
								.build()).toList())
						.build()).toList())
				.build();
	}

	private static String trimToNull(String v) {
		if (v == null) return null;
		String t = v.trim();
		return t.isEmpty() ? null : t;
	}

	private OrderContact resolveOrderContact(OrderCreateRequest request) {
		String buyerName = trimToNull(request.getBuyerName());
		String buyerPhone = trimToNull(request.getBuyerPhone());

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || auth.getName() == null || !auth.isAuthenticated()) {
			return new OrderContact(buyerName, buyerPhone);
		}

		User user = userRepository.findByUsername(auth.getName()).orElse(null);
		if (user == null) {
			return new OrderContact(buyerName, buyerPhone);
		}

		boolean isStaffUser = "ADMIN".equals(user.getRole()) || "SUPER_ADMIN".equals(user.getRole());
		if (!isStaffUser) {
			return new OrderContact(buyerName, buyerPhone);
		}

		return new OrderContact(
				buyerName != null ? buyerName : trimToNull(user.getUsername()),
				buyerPhone != null ? buyerPhone : trimToNull(user.getPhone())
		);
	}

	private record OrderContact(String buyerName, String buyerPhone) {
	}
}
