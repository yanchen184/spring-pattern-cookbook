package com.interview.api.controller;

import com.interview.api.dto.response.ApiResponse;
import com.interview.api.dto.response.ProductResponse;
import com.interview.api.logging.annotation.Loggable;
import com.interview.api.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * Product REST Controller
 * Handles HTTP requests for Product operations
 * <p>
 * API Endpoints:
 * - GET /api/Product/{product_id} - Get product by ID
 * - GET /api/Product - Get all products
 * - GET /api/Product/category/{category_id} - Get products by category
 */
@RestController
@RequestMapping("/api/Product")
@RequiredArgsConstructor
@Loggable
public class ProductController
{

	private final ProductService productService;

	/**
	 * GET /api/Product/{product_id}
	 * Retrieves a product by its ID with category information
	 *
	 * @param productId the product ID
	 * @return ProductResponse with product details
	 */
	@GetMapping("/{product_id}")
	public ResponseEntity<ApiResponse<ProductResponse>> getProductById(
			@PathVariable("product_id") Long productId)
	{

		ProductResponse product = productService.getProductById(productId);

		return ResponseEntity.ok(ApiResponse.success("Product retrieved successfully", product));
	}

	/**
	 * GET /api/Product
	 * Retrieves all products
	 *
	 * @return List of all products
	 */
	@GetMapping
	public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts()
	{

		List<ProductResponse> products = productService.getAllProducts();

		return ResponseEntity.ok(ApiResponse.success(
				String.format("Retrieved %d products", products.size()),
				products));
	}

	/**
	 * GET /api/Product/category/{category_id}
	 * Retrieves all products in a specific category
	 *
	 * @param categoryId the category ID
	 * @return List of products in the category
	 */
	@GetMapping("/category/{category_id}")
	public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByCategory(
			@PathVariable("category_id") Long categoryId)
	{

		List<ProductResponse> products = productService.getProductsByCategory(categoryId);

		return ResponseEntity.ok(ApiResponse.success(
				String.format("Retrieved %d products in category %d", products.size(), categoryId),
				products));
	}
}
