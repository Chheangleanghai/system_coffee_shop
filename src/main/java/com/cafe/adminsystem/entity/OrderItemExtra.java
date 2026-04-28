package com.cafe.adminsystem.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order_item_extras")
public class OrderItemExtra {
	@Builder.Default
	@EmbeddedId
	private Id id = new Id();

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@MapsId("orderItemId")
	@JoinColumn(name = "order_item_id", nullable = false)
	private OrderItem orderItem;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@MapsId("extraId")
	@JoinColumn(name = "extra_id", nullable = false)
	private Extra extra;

	@Column(name = "extra_name", nullable = false, length = 150)
	private String extraName;

	@Column(name = "extra_price", nullable = false, precision = 12, scale = 2)
	private BigDecimal extraPrice;

	@Embeddable
	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Id implements Serializable {
		@Column(name = "order_item_id")
		private Long orderItemId;

		@Column(name = "extra_id")
		private Long extraId;

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (o == null || getClass() != o.getClass()) return false;
			Id id = (Id) o;
			if (orderItemId == null ? id.orderItemId != null : !orderItemId.equals(id.orderItemId)) return false;
			return extraId == null ? id.extraId == null : extraId.equals(id.extraId);
		}

		@Override
		public int hashCode() {
			int result = orderItemId != null ? orderItemId.hashCode() : 0;
			result = 31 * result + (extraId != null ? extraId.hashCode() : 0);
			return result;
		}
	}
}
