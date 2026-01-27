package com.interview.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;


/**
 * Order Entity
 * Represents orders placed by users for products
 */
@Entity
@Table(name = "orders")  // 'order' is a reserved keyword in SQL
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order
{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "order_id")
	private Long orderId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", nullable = false)
	private Product product;

	@Column(name = "order_amount", nullable = false)
	private Integer orderAmount;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	@Builder.Default
	private OrderStatus status = OrderStatus.PENDING;

	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@LastModifiedDate
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	/**
	 * Calculate total cost including tax
	 * Formula: order_amount x unit_price x (1 + tax_rate)
	 *
	 * @return total cost with tax, rounded to 2 decimal places
	 */
	public BigDecimal calculateTotalCost()
	{
		if (product == null || orderAmount == null)
		{
			return BigDecimal.ZERO;
		}

		BigDecimal unitPrice = product.getUnitPrice();
		BigDecimal taxRate = product.getTaxRate();

		if (unitPrice == null || taxRate == null)
		{
			return BigDecimal.ZERO;
		}

		// totalCost = orderAmount * unitPrice * (1 + taxRate)
		BigDecimal amount = BigDecimal.valueOf(orderAmount);
		BigDecimal taxMultiplier = BigDecimal.ONE.add(taxRate);

		return amount
				.multiply(unitPrice)
				.multiply(taxMultiplier)
				.setScale(2, RoundingMode.HALF_UP);
	}

	/**
	 * Order status enumeration
	 */
	public enum OrderStatus
	{
		PENDING,
		CONFIRMED,
		PROCESSING,
		SHIPPED,
		DELIVERED,
		CANCELLED
	}
}
