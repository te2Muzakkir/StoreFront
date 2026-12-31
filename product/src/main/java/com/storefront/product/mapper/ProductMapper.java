package com.storefront.product.mapper;

import com.storefront.product.dto.ProductRequestDto;
import com.storefront.product.dto.ProductResponseDto;
import com.storefront.product.entity.Product;

public class ProductMapper {

	public static ProductResponseDto mapToProductDto(Product product, ProductResponseDto productDto) {
		productDto.setActive(product.isActive());
		productDto.setCategoryId(product.getCategoryId());
		productDto.setDescription(product.getDescription());
		productDto.setName(product.getName());
		productDto.setPrice(product.getPrice());
		productDto.setSellerId(product.getSellerId());
		productDto.setProductId(product.getId());
		productDto.setCreatedAt(product.getCreatedAt());
		productDto.setUpdatedAt(product.getUpdatedAt());
		return productDto;
	}

	public static Product mapToProduct(ProductRequestDto productDto, Product product) {
		product.setActive(productDto.isActive());
		product.setCategoryId(productDto.getCategoryId());
		product.setDescription(productDto.getDescription());
		product.setName(productDto.getName());
		product.setPrice(productDto.getPrice());
		product.setSellerId(productDto.getSellerId());
		return product;
	}

}