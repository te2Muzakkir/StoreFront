package com.storefront.product.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.storefront.product.dto.ProductRequestDto;
import com.storefront.product.dto.ProductResponseDto;

@Service
public interface ProductService {

	public void create(ProductRequestDto productDto);

	public List<ProductResponseDto> getProducts(String search, Long categoryId);

	public ProductResponseDto getProduct(String id);
	
	public boolean update(ProductRequestDto productDto);

	public boolean updateStatus(Long id, boolean state);
	
}