package com.interview.api.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


/**
 * ProductCategory Entity
 * Represents product categories with associated tax rates
 */
@Entity
@Table(name = "product_category")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductCategory
{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "category_id")
	private Long categoryId;

	@Column(name = "category_name", nullable = false, unique = true, length = 100)
	private String categoryName;

	/**
	 * Tax rate as a decimal (e.g., 0.05 for 5%)
	 */
	@Column(name = "tax_rate", nullable = false, precision = 5, scale = 4)
	private BigDecimal taxRate;

	@OneToMany(mappedBy = "productCategory", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@Builder.Default
	private List<Product> products = new ArrayList<>();

	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@LastModifiedDate
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	/**
	 * Helper method to add product and maintain bidirectional relationship
	 */
	public void addProduct(Product product)
	{
		products.add(product);
		product.setProductCategory(this);
	}

	/**
	 * Helper method to remove product and maintain bidirectional relationship
	 */
	public void removeProduct(Product product)
	{
		products.remove(product);
		product.setProductCategory(null);
	}
}
