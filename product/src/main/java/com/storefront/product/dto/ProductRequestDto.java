package com.storefront.product.dto;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class ProductRequestDto {
	
	private Long productId;
	private Long sellerId;
	private Long categoryId;
	private String name;
	private String description;
	private BigDecimal price;
	private boolean active;
	private Integer quantity;
	private List<MultipartFile> images;

}