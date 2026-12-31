package com.storefront.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class ProductResponseDto {
	
	private Long productId;
	private Long sellerId;
	private Long categoryId;
	private String name;
	private String description;
	private BigDecimal price;
	private boolean active;
	private Integer quantity;
	private List<ProductImageDto> images;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;

}